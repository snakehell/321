package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsForAddingToPlanBatchQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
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

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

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
        Condition condition = actualLoadingData.field(LOADING_DATE).isNull();

        if (planBatch.getDestinationPoint() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(planBatch.getDestinationPoint().getId()));
        }

        if (planBatch.getShippingPeriod() != null) {
            LocalDate since = planBatch.getShippingPeriod().atDay(1);
            LocalDate till = planBatch.getShippingPeriod().atEndOfMonth();

            condition = condition.and(TANKERLOADS.SHIPPING_DATE_SINCE.between(since, till)
                    .or(TANKERLOADS.SHIPPING_DATE_TILL.between(since, till)));
        }

        if (planBatch.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(planBatch.getCargoType().name()));

            if (planBatch.getCargoType() == CargoType.OIL) {
                if (planBatch.getOilType() != null) {
                    condition = condition.and(notExists(
                            selectOne()
                                    .from(TANKERLOAD_POSITIONS)
                                    .join(PLAN_BATCHES).on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                                    .where(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                                    .and(PLAN_BATCHES.CARGO_TYPE.eq(planBatch.getCargoType().name()))
                                    .and(PLAN_BATCHES.OIL_TYPE_ID.notEqual(planBatch.getOilType().getId()))));
                } else {
                    condition = falseCondition();
                }
            }
        }
        return condition;
    }
}
