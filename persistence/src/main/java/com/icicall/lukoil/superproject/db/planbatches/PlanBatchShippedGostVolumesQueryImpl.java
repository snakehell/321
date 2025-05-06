package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchShippedGostVolumesQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.DISPATCH;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.buildGostVolumeQuery;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchShippedGostVolumesQueryImpl implements PlanBatchShippedGostVolumesQuery {

    Jooq jooq;

    public Map<Integer, BigDecimal> perform(@NonNull Collection<Integer> planBatchIds) {
        val gostVolumeSubquery = buildGostVolumeQuery(DISPATCH, PLAN_BATCHES.ID);

        return jooq.create()
                .select(PLAN_BATCHES.ID, gostVolumeSubquery.field(MASS_GOST))
                .from(PLAN_BATCHES)
                .outerApply(gostVolumeSubquery)
                .where(PLAN_BATCHES.ID.in(planBatchIds))
                .fetchMap(PLAN_BATCHES.ID, MASS_GOST);
    }
}
