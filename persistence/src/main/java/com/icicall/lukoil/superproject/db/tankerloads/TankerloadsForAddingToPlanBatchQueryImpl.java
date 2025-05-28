package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.planbatches.TankerloadsForAddingToPlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import lombok.AccessLevel;
import lombok.NonNull;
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
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsForAddingToPlanBatchQueryImpl implements TankerloadsForAddingToPlanBatchQuery {

    Jooq jooq;

    @Override
    public List<Tankerload> perform(@NonNull TankerloadsForAddingToPlanBatchSearchCriteria searchCriteria) {
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);

        var query = jooq.create()
                .select(TANKERLOADS.asterisk())
                .from(TANKERLOADS)
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TANKERLOADS.SHIPMENT_CONDITION_ID))
                .outerApply(actualLoadingData)
                .where(buildCondition(searchCriteria, actualLoadingData));

        return jooq.fetch(query, Tankerload.class);
    }

    private Condition buildCondition(TankerloadsForAddingToPlanBatchSearchCriteria searchCriteria,
                                     Select<? extends Record> actualLoadingData) {
        Condition condition = actualLoadingData.field(LOADING_DATE).isNull()
                .and(TANKERLOADS.DELETED.isFalse())
                .and(TANKERLOADS.READINESS_STATUS.eq(ReadinessStatus.COMPLETE.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA));

        PlanBatchDto planBatch = searchCriteria.getPlanBatch();
        if (planBatch == null
                || planBatch.getShippingPeriod() == null
                || planBatch.getCargoType() == null) {

            return falseCondition();
        }

        LocalDate dateSince = planBatch.getShippingPeriod().atDay(1);
        LocalDate dateTill = planBatch.getShippingPeriod().atEndOfMonth();

        condition = condition.and((TANKERLOADS.TRANSFERRING.isFalse()
                .and(TANKERLOADS.SHIPPING_DATE_TILL.between(dateSince, dateTill)))
                .or(TANKERLOADS.TRANSFERRING.isTrue()
                        .and(TANKERLOADS.PLAN_BATCH_SINCE.le(dateSince))
                        .and(TANKERLOADS.PLAN_BATCH_TILL.ge(dateSince))));

        condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(planBatch.getCargoType().name()));

        RouteNodeDto departurePort = planBatch.getDeparturePort();
        RouteNodeDto departurePoint = planBatch.getDeparturePoint();
        RouteNodeDto destinationPoint = planBatch.getDestinationPoint();
        MaterialTechnicalResourceNodeDto material = planBatch.getMaterial();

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
                    && planBatch.getPlanBatchType() == PlanBatchType.PURCHASING_BATCH) {

            if (destinationPoint == null) {
                return falseCondition();
            }
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(destinationPoint.getId()));
        }

        if (planBatch.getPlanBatchType().isOilProduct()) {

            if (material == null) {
                return falseCondition();
            }

            condition = condition.and(exists(checkPositionsWithMaterialExists(material.getId())))
                    .and(TANKERLOADS.DEPARTURE_POINT_ID.in(searchCriteria.getPossibleTankerloadPortIds()));
        }

        return condition;
    }

    private Select<? extends Record> checkPositionsWithMaterialExists(UUID materialId) {
        return selectOne()
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(materialId))
                        .andNot(TANKERLOAD_POSITIONS.DELETED));
    }
}
