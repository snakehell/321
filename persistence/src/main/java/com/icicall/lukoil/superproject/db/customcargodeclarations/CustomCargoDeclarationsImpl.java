package com.icicall.lukoil.superproject.db.customcargodeclarations;

import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarations;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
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
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATION_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_DECLARATION_TYPES;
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
    public Optional<CustomCargoDeclaration> findByTemporaryDeclaration(@NonNull CustomCargoDeclarationDto declaration) {
        val temporaryCargoDeclarations = CUSTOM_CARGO_DECLARATIONS.as("temporary_cargo_declarations");

        var query = jooq.create()
                .select()
                .from(CUSTOM_CARGO_DECLARATIONS)
                .join(CUSTOM_CARGO_DECLARATION_POSITIONS)
                    .on(CUSTOM_CARGO_DECLARATIONS.ID.eq(CUSTOM_CARGO_DECLARATION_POSITIONS.CUSTOM_CARGO_DECLARATION_ID))
                .join(temporaryCargoDeclarations).on(CUSTOM_CARGO_DECLARATION_POSITIONS.TEMPORARY_CUSTOM_DECLARATION_ID
                        .eq(temporaryCargoDeclarations.ID))
                .where(CUSTOM_CARGO_DECLARATION_POSITIONS.TEMPORARY_CUSTOM_DECLARATION_ID.eq(declaration.getId()));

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
                .join(SUPPLY_CONDITIONS).on(CUSTOM_CARGO_DECLARATIONS.SUPPLY_CONDITION_ID.eq(SUPPLY_CONDITIONS.ID))
                .leftJoin(SUPPLY_DIRECTIONS).on(CUSTOM_CARGO_DECLARATIONS.SUPPLY_DIRECTION_ID.eq(SUPPLY_DIRECTIONS.ID))
                .leftJoin(CUSTOM_DECLARATION_TYPES)
                    .on(CUSTOM_CARGO_DECLARATIONS.TYPE_ID.eq(CUSTOM_DECLARATION_TYPES.ID))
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

        if (searchCriteria.getContractId() != null) {
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.CONTRACT_ID.eq(searchCriteria.getContractId()));
        }

        if (searchCriteria.getTermType() != null) {
            condition = condition.and(CUSTOM_DECLARATION_TYPES.TERM_TYPE.eq(searchCriteria.getTermType().name()));
        }

        if (searchCriteria.getRecipientId() != null) {
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.RECIPIENT_ID.eq(searchCriteria.getRecipientId()));
        }

        if (searchCriteria.getSupplyConditionId() != null) {
            condition = condition.and(
                    CUSTOM_CARGO_DECLARATIONS.SUPPLY_CONDITION_ID.eq(searchCriteria.getSupplyConditionId()));
        }

        if (searchCriteria.getSupplyDirectionId() != null) {
            condition = condition.and(
                    CUSTOM_CARGO_DECLARATIONS.SUPPLY_DIRECTION_ID.eq(searchCriteria.getSupplyDirectionId()));
        }

        if (searchCriteria.getStartDate() != null) {
            condition = condition.and(
                    CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE.ge(searchCriteria.getStartDate()));
        }

        return condition;
    }
}
