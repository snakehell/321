package com.icicall.lukoil.superproject.db.planbatchtypes;

import com.icicall.lukoil.superproject.application.planbatchtypes.UserPlanBatchTypeRestrictionsQuery;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.PlanBatchTypeConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATION_CARGO_TYPES;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserPlanBatchTypeRestrictionsQueryImpl implements UserPlanBatchTypeRestrictionsQuery {
    Jooq jooq;

    @Override
    public List<PlanBatchType> perform(@NotBlank String username) {
        val planBatchTypeConverter = new PlanBatchTypeConverter();
        val userCargoTypeRestrictions = buildUniqueUserCargoTypeRestrictions(username);

        return jooq.create()
                .select(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE)
                .from(userCargoTypeRestrictions)
                .join(BUSINESS_OPERATION_CARGO_TYPES)
                    .on(BUSINESS_OPERATION_CARGO_TYPES.CARGO_TYPE.eq(userCargoTypeRestrictions.field(CARGO_TYPE)))
                .join(BUSINESS_OPERATIONS)
                    .on(BUSINESS_OPERATIONS.ID.eq(BUSINESS_OPERATION_CARGO_TYPES.BUSINESS_OPERATION_ID))
                .fetch(r -> r.get(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE, planBatchTypeConverter));
    }
}
