package com.icicall.lukoil.superproject.db.counterparties;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowRestriction;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS_BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_HISTORIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_ROLES;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerRestriction;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class CounterpartiesView {
    static Condition buildCondition(@NonNull CounterpartySearchCriteria searchCriteria,
                                    @NonNull Field<Boolean> foundByHistoryName) {
        Condition condition = noCondition();

        if (searchCriteria.isRestricted()) {
            condition = condition.and(buildProducerRestriction(searchCriteria.getUsername(), COUNTERPARTIES.ID));
        }

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            Condition historyNameTemplateSearchCondition;
            if (!searchCriteria.isSearchByActiveName()) {

                historyNameTemplateSearchCondition = foundByHistoryName.isNull()
                        .and(buildHistoryExistsCondition(COUNTERPARTIES.ID, template))
                        .or(foundByHistoryName);
            } else {
                historyNameTemplateSearchCondition = noCondition();
            }

            condition = condition.and(buildActiveNameSearchCondition(template)
                    .or(historyNameTemplateSearchCondition));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(COUNTERPARTIES.CODE.eq(searchCriteria.getCode()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRoles()) || searchCriteria.isOnlyUsedSign()) {
            val existenceCheckQuery = selectOne()
                    .from(COUNTERPARTY_ROLES)
                    .where(COUNTERPARTY_ROLES.COUNTERPARTY_ID.eq(COUNTERPARTIES.ID));

            if (!CollectionUtils.isEmpty(searchCriteria.getRoles())) {
                List<String> roles = searchCriteria.getRoles()
                        .stream()
                        .map(Enum::name)
                        .toList();
                existenceCheckQuery.and(COUNTERPARTY_ROLES.ROLE.in(roles));
            }

            condition = condition.and(exists(existenceCheckQuery));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(COUNTERPARTIES.ID.in(searchCriteria.getIds()));
        }

        if (searchCriteria.getCargoFlowRestriction() != null) {
            condition = condition.and(buildCargoFlowCondition(searchCriteria.getCargoFlowRestriction()));
        }

        return condition;
    }

    static Condition buildCondition(@NonNull CounterpartySearchCriteria searchCriteria) {
        return buildCondition(searchCriteria, inline((Boolean) null));
    }

    static Condition buildHistoryExistsCondition(@NonNull Field<UUID> counterpartyId,
                                                 @NonNull String nameTemplate) {
        return exists(selectFrom(COUNTERPARTY_HISTORIES)
                .where(COUNTERPARTY_HISTORIES.COUNTERPARTY_ID.eq(counterpartyId)
                        .and(COUNTERPARTY_HISTORIES.NAME.likeIgnoreCase(nameTemplate)
                                .or(COUNTERPARTY_HISTORIES.FULL_NAME.likeIgnoreCase(nameTemplate))
                                .or(COUNTERPARTY_HISTORIES.ENGLISH_NAME.likeIgnoreCase(nameTemplate)))));
    }

    static Condition buildActiveNameSearchCondition(@NonNull String template) {
        return COUNTERPARTIES.NAME.likeIgnoreCase(template)
                .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(template))
                .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(template))
                .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(template));
    }

    private static Condition buildCargoFlowCondition(@NonNull CargoFlowRestriction restriction) {
        Condition condition = noCondition();

        if (restriction.getBusinessOperationId() != null) {
            condition = condition.and(
                    CARGO_FLOWS_BUSINESS_OPERATIONS.BUSINESS_OPERATION_ID.eq(restriction.getBusinessOperationId()));
        }

        if (restriction.getMarket() != null) {
            condition = condition.and(CARGO_FLOWS.MARKET.eq(restriction.getMarket().name()));
        }

        if (restriction.getCargoType() != null) {
            condition = condition.and(CARGO_FLOWS.CARGO_TYPE.eq(restriction.getCargoType().name()));
        }

        if (StringUtils.hasText(restriction.getUsername())) {
            condition = condition.and(buildProducerSalesPlaceRestriction(restriction.getUsername(),
                    CARGO_FLOWS.PRODUCER_ID,
                    CARGO_FLOWS.SALES_PLACES_ID));
        }

        return exists(selectOne()
                .from(CARGO_FLOWS)
                .join(CARGO_FLOWS_BUSINESS_OPERATIONS)
                    .on(CARGO_FLOWS.ID.eq(CARGO_FLOWS_BUSINESS_OPERATIONS.CARGO_FLOW_ID))
                .where(CARGO_FLOWS.PRODUCER_ID.eq(COUNTERPARTIES.ID)
                        .and(CARGO_FLOWS.ACTIVE.isTrue())
                        .and(condition)));
    }
}
