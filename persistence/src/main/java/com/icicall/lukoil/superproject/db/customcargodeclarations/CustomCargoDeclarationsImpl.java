package com.icicall.lukoil.superproject.db.customcargodeclarations;

import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarations;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomCargoDeclarationsImpl implements CustomCargoDeclarations {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<CustomCargoDeclaration> findByNumber(@NonNull String number) {
        var query = jooq.create()
                .selectFrom(CUSTOM_CARGO_DECLARATIONS)
                .where(CUSTOM_CARGO_DECLARATIONS.NUMBER.eq(number));

        return jooq.fetchOptional(query, CustomCargoDeclaration.class);
    }

    @Override
    public CustomCargoDeclaration add(CustomCargoDeclaration customCargoDeclaration) {
        return entityManager.merge(customCargoDeclaration);
    }

    @Override
    public CustomCargoDeclaration get(UUID id) {
        return entityManager.find(CustomCargoDeclaration.class, id);
    }

    @Override
    public Collection<CustomCargoDeclaration> getAll(@NonNull CustomCargoDeclarationSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(CUSTOM_CARGO_DECLARATIONS)
                .join(COUNTERPARTIES).on(CUSTOM_CARGO_DECLARATIONS.RECIPIENT_ID.eq(COUNTERPARTIES.ID))
                .join(SUPPLY_DIRECTIONS).on(CUSTOM_CARGO_DECLARATIONS.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .join(SUPPLY_CONDITIONS).on(CUSTOM_CARGO_DECLARATIONS.SUPPLY_CONDITION_ID.eq(SUPPLY_CONDITIONS.ID))
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, CustomCargoDeclaration.class);
    }

    private Condition buildCondition(CustomCargoDeclarationSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.ID
                    .in(searchCriteria.getIds()));
        }

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER.likeIgnoreCase(pattern));
        }

        if (StringUtils.hasText(searchCriteria.getRecipientTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getRecipientTemplate());
            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getSupplyDirectionTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getSupplyDirectionTemplate());
            condition = condition.and(SUPPLY_DIRECTIONS.NAME.likeIgnoreCase(pattern)
                    .or(SUPPLY_DIRECTIONS.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getSupplyConditionTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getSupplyConditionTemplate());
            condition = condition.and(SUPPLY_CONDITIONS.NAME.likeIgnoreCase(pattern)
                    .or(SUPPLY_CONDITIONS.CODE.likeIgnoreCase(pattern)));
        }

        return condition;
    }
}
