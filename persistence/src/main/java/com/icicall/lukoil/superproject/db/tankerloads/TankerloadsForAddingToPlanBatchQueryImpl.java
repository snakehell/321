package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static org.jooq.impl.DSL.falseCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsForAddingToPlanBatchQueryImpl implements TankerloadsForAddingToPlanBatchQuery {

    Jooq jooq;

    @Override
    public List<Tankerload> perform(PlanBatchDto planBatch) {
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        var query = jooq.create()
                .select(TANKERLOADS.asterisk())
                .from(TANKERLOADS)
                .outerApply(actualLoadingData)
                .where(buildCondition(planBatch, actualLoadingData))
                .orderBy(TANKERLOADS.SHIPPING_DATE_SINCE);
        return jooq.fetch(query, Tankerload.class);
    }

    private Condition buildCondition(PlanBatchDto planBatch,
                                     Select<? extends Record> actualLoadingData) {
        Condition condition = actualLoadingData.field(LOADING_DATE).isNull()
                .and(TANKERLOADS.DELETED.isFalse());

        if (planBatch.getShippingPeriod() == null || planBatch.getCargoType() == null) {
            return falseCondition();
        }

        LocalDate dateSince = planBatch.getShippingPeriod().atDay(1);
        LocalDate dateTill = planBatch.getShippingPeriod().atEndOfMonth();

        condition = condition.and(TANKERLOADS.SHIPPING_DATE_SINCE.between(dateSince, dateTill)
                .and(TANKERLOADS.CARGO_TYPE.eq(planBatch.getCargoType().name())));

        RouteNodeDto departurePort = planBatch.getDeparturePort();
        RouteNodeDto departurePoint = planBatch.getDeparturePoint();
        RouteNodeDto destinationPoint = planBatch.getDestinationPoint();

        if (planBatch.getBusinessOperation().getShipmentCondition().isSea()
                && planBatch.getBusinessOperation().isTransportable()) {
            if (departurePort == null) {
                return falseCondition();
            }
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(departurePort.getId()));
        }

        if (planBatch.getBusinessOperation().getShipmentCondition().isSea()
                && !planBatch.getBusinessOperation().isTransportable()) {
            if (departurePoint == null) {
                return falseCondition();
            }
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(departurePoint.getId()));
        }

        if (planBatch.getBusinessOperation().getShipmentCondition().isRiver()
                    && planBatch.getPlanBatchType().equals(PlanBatchType.PURCHASING_BATCH)) {
            if (destinationPoint == null) {
                return falseCondition();
            }
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(destinationPoint.getId()));
        }
        return condition;
    }
}
