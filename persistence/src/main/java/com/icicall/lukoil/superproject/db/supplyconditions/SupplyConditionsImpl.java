package com.icicall.lukoil.superproject.db.supplyconditions;

import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditions;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyConditionsImpl implements SupplyConditions {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<SupplyCondition> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SUPPLY_CONDITIONS)
                .where(SUPPLY_CONDITIONS.CODE.eq(code));

        return jooq.fetchOptional(query, SupplyCondition.class);
    }

    @Override
    public SupplyCondition add(SupplyCondition supplyCondition) {
        return entityManager.merge(supplyCondition);
    }
}
