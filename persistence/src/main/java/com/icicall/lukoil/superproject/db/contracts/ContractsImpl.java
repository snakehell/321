package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.application.contracts.Contracts;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.contracts.Contract;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractsImpl implements Contracts {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Contract> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(CONTRACTS)
                .where(CONTRACTS.CODE.eq(code));

        return jooq.fetchOptional(query, Contract.class);
    }

    @Override
    @Transactional
    public Contract add(Contract contract) {
        return entityManager.merge(contract);
    }
}
