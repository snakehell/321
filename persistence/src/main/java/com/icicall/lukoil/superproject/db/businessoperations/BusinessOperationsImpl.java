package com.icicall.lukoil.superproject.db.businessoperations;

import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationsImpl implements BusinessOperations {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<BusinessOperation> getAllByPlanBatchType(@NonNull PlanBatchType planBatchType) {
        val query = jooq.create()
                .select()
                .from(BUSINESS_OPERATIONS)
                .where(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.eq(planBatchType.name()));
        return jooq.fetch(query, BusinessOperation.class);
    }

    @Override
    public BusinessOperation get(UUID id) {
        return entityManager.find(BusinessOperation.class, id);
    }

    @Override
    public Collection<BusinessOperation> getAll() {
        val query = jooq.create()
                .select()
                .from(BUSINESS_OPERATIONS);
        return jooq.fetch(query, BusinessOperation.class);
    }
}
