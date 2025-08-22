package com.icicall.lukoil.superproject.db.counterparties;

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

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_HISTORIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_ROLES;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerRestriction;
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
}
