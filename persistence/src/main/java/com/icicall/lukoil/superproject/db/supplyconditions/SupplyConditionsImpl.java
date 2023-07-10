package com.icicall.lukoil.superproject.db.supplyconditions;

import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditions;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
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

import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;
import static org.jooq.impl.DSL.noCondition;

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

    @Override
    public SupplyCondition get(UUID id) {
        return entityManager.find(SupplyCondition.class, id);
    }

    @Override
    public Collection<SupplyCondition> getAll(@NonNull SupplyConditionSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(SUPPLY_CONDITIONS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, SupplyCondition.class);
    }

    private Condition buildCondition(SupplyConditionSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            condition = condition.and(SUPPLY_CONDITIONS.NAME.likeIgnoreCase(template)
                    .or(SUPPLY_CONDITIONS.DESCRIPTION.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(SUPPLY_CONDITIONS.CODE.eq(searchCriteria.getCode()));
        }

        return condition;
    }
}
