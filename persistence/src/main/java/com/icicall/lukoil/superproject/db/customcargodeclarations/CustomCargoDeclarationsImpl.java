package com.icicall.lukoil.superproject.db.customcargodeclarations;

import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarations;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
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

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_CARGO_DECLARATION_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.CUSTOM_DECLARATION_TYPES;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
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
        val recipients = COUNTERPARTIES.as("recipients");
        val producers = COUNTERPARTIES.as("ccd_producers");
        val commissionContracts = CONTRACTS.as("commission_contracts");
        val salesContracts = CONTRACTS.as("sales_contracts");

        var query = jooq.create()
                .select()
                .from(CUSTOM_CARGO_DECLARATIONS)
                .leftJoin(CUSTOM_DECLARATION_TYPES)
                    .on(CUSTOM_CARGO_DECLARATIONS.TYPE_ID.eq(CUSTOM_DECLARATION_TYPES.ID))
                .join(recipients)
                    .on(recipients.ID.eq(CUSTOM_CARGO_DECLARATIONS.RECIPIENT_ID))
                .join(salesContracts)
                    .on(salesContracts.ID.eq(CUSTOM_CARGO_DECLARATIONS.CONTRACT_ID))
                .leftJoin(commissionContracts)
                    .on(commissionContracts.ID.eq(CUSTOM_CARGO_DECLARATIONS.COMMISSION_CONTRACT_ID))
                .leftJoin(producers)
                    .on(producers.ID.eq(
                        coalesce(commissionContracts.CUSTOMER_ID, CUSTOM_CARGO_DECLARATIONS.CONSIGNOR_ID)))
                .where(buildCondition(searchCriteria, recipients, producers, salesContracts, commissionContracts));

        return jooq.fetch(query, CustomCargoDeclaration.class);
    }

    private Condition buildCondition(CustomCargoDeclarationSearchCriteria searchCriteria,
                                     Counterparties recipients,
                                     Counterparties producers,
                                     Contracts salesContracts,
                                     Contracts commissionContracts) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.ID
                    .in(searchCriteria.getIds()));
        }

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.EXTERNAL_NUMBER.likeIgnoreCase(pattern));
        }

        if (searchCriteria.getTermType() != null) {
            condition = condition.and(CUSTOM_DECLARATION_TYPES.TERM_TYPE.eq(searchCriteria.getTermType().name()));
        }

        if (searchCriteria.getRecipientId() != null) {
            condition = condition.and(CUSTOM_CARGO_DECLARATIONS.RECIPIENT_ID.eq(searchCriteria.getRecipientId()));
        }

        if (StringUtils.hasText(searchCriteria.getRecipientNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getRecipientNameTemplate());
            condition = condition.and(recipients.NAME.likeIgnoreCase(pattern)
                    .or(recipients.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(recipients.FULL_NAME.likeIgnoreCase(pattern))
                    .or(recipients.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and((producers.ID.eq(searchCriteria.getProducerId())));
        }

        if (StringUtils.hasText(searchCriteria.getProducerNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getProducerNameTemplate());
            condition = condition.and(producers.NAME.likeIgnoreCase(pattern)
                    .or(producers.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(producers.FULL_NAME.likeIgnoreCase(pattern))
                    .or(producers.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (StringUtils.hasText(searchCriteria.getSalesContractNumber())) {
            condition = condition.and(salesContracts.FULL_NUMBER.eq(searchCriteria.getSalesContractNumber()));
        }

        if (StringUtils.hasText(searchCriteria.getCommissionContractNumber())) {
            condition = condition.and(commissionContracts.FULL_NUMBER.eq(searchCriteria.getCommissionContractNumber()));
        }

        if (searchCriteria.getSupplyConditionId() != null) {
            condition = condition.and(
                    CUSTOM_CARGO_DECLARATIONS.SUPPLY_CONDITION_ID.eq(searchCriteria.getSupplyConditionId()));
        }

        if (searchCriteria.getStartDate() != null) {
            condition = condition.and(
                    CUSTOM_CARGO_DECLARATIONS.REGISTRATION_DATE.ge(searchCriteria.getStartDate()));
        }

        if (searchCriteria.isRestricted()) {
            val producerRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    CUSTOM_CARGO_DECLARATIONS.CONSIGNOR_ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        return condition;
    }
}
