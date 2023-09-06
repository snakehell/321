package com.icicall.lukoil.superproject.db.businessoperations;

import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationsImpl implements BusinessOperations {
    Jooq jooq;

    @Override
    public Collection<BusinessOperation> getAll(@NonNull BusinessOperationSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(BUSINESS_OPERATIONS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, BusinessOperation.class);
    }

    private Condition buildCondition(BusinessOperationSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getPlanBatchType() != null) {
            condition = condition.and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.eq(searchCriteria.getPlanBatchType().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(exists(selectOne()
                    .from(BUSINESS_OPERATIONS)
                    .where(BUSINESS_OPERATIONS.ID.in(searchCriteria.getIds()))));
        }

        return condition;
    }
}
