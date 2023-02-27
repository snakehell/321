package com.icicall.lukoil.superproject.db.supplydirections;

import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirections;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyDirectionsImpl implements SupplyDirections {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<SupplyDirection> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SUPPLY_DIRECTIONS)
                .where(SUPPLY_DIRECTIONS.CODE.eq(code));

        return jooq.fetchOptional(query, SupplyDirection.class);
    }

    @Override
    @Transactional
    public SupplyDirection add(SupplyDirection supplyDirection) {
        return entityManager.merge(supplyDirection);
    }
}
