package com.icicall.lukoil.superproject.db.supplydirections;

import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirections;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static org.jooq.impl.DSL.noCondition;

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

    @Override
    public Collection<SupplyDirection> getAll(@NonNull SupplyDirectionSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(SUPPLY_DIRECTIONS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, SupplyDirection.class);
    }

    @Override
    public SupplyDirection get(UUID id) {
        return entityManager.find(SupplyDirection.class, id);
    }

    private Condition buildCondition(SupplyDirectionSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(SUPPLY_DIRECTIONS.NAME.likeIgnoreCase(template)
                    .or(SUPPLY_DIRECTIONS.ENGLISH_NAME.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(SUPPLY_DIRECTIONS.CODE.eq(searchCriteria.getCode()));
        }

        return condition;
    }
}
