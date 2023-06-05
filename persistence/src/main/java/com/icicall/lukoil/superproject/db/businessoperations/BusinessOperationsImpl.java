package com.icicall.lukoil.superproject.db.businessoperations;

import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationsImpl implements BusinessOperations {
    Jooq jooq;

    @Override
    public Optional<BusinessOperation> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(BUSINESS_OPERATIONS)
                .where(BUSINESS_OPERATIONS.CODE.eq(code));

        return jooq.fetchOptional(query, BusinessOperation.class);
    }

    @Override
    public Collection<BusinessOperation> getAll() {
        val query = jooq.create()
                .select()
                .from(BUSINESS_OPERATIONS);
        return jooq.fetch(query, BusinessOperation.class);
    }
}
