package com.icicall.lukoil.superproject.db.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.Counterparties;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_HISTORIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_ROLES;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_ENCODING_DICTIONARIES;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartiesImpl implements Counterparties {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Counterparty> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(COUNTERPARTIES)
                .where(COUNTERPARTIES.CODE.eq(code));

        return jooq.fetchOptional(query, Counterparty.class);
    }

    @Override
    public Optional<Counterparty> findByCode(String code,
                                             ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        val query = jooq.create()
                .select(COUNTERPARTIES.asterisk())
                .from(COUNTERPARTIES)
                .join(EXTERNAL_ENCODING_DICTIONARIES)
                    .on(EXTERNAL_ENCODING_DICTIONARIES.DICTIONARY_CODE.eq(COUNTERPARTIES.CODE))
                    .and(EXTERNAL_ENCODING_DICTIONARIES.DOCUMENT_TYPE
                            .eq(ExternalEncodingDictionaryDocumentType.COUNTERPARTY.name()))
                .where(EXTERNAL_ENCODING_DICTIONARIES.EXTERNAL_CODE.eq(code))
                    .and(EXTERNAL_ENCODING_DICTIONARIES.BELONGING.eq(externalEncodingDictionaryBelonging.name()));

        return jooq.fetchOptional(query, Counterparty.class);
    }

    @Override
    @Transactional
    public Counterparty add(Counterparty counterparty) {
        return entityManager.merge(counterparty);
    }

    @Override
    public Counterparty get(UUID id) {
        return entityManager.find(Counterparty.class, id);
    }

    @Override
    public Collection<Counterparty> getAll(@NonNull CounterpartySearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(COUNTERPARTIES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Counterparty.class);
    }

    private Condition buildCondition(CounterpartySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.isRestricted()) {
            val producerRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    COUNTERPARTIES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCER);

            condition = condition.and(producerRestriction);
        }

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());

            Condition historyNameTemplateSearchCondition;
            if (!searchCriteria.isSearchByActiveName()) {
                historyNameTemplateSearchCondition = buildHistoryExistsCondition(COUNTERPARTIES.ID, template);
            } else {
                historyNameTemplateSearchCondition = noCondition();
            }

            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(template)
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(template))
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(template))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(template))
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
                        .collect(Collectors.toList());
                existenceCheckQuery.and(COUNTERPARTY_ROLES.ROLE.in(roles));
            }

            condition = condition.and(exists(existenceCheckQuery));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(COUNTERPARTIES.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }

    private Condition buildHistoryExistsCondition(@NonNull Field<UUID> counterpartyId, @NonNull String nameTemplate) {
        return exists(selectFrom(COUNTERPARTY_HISTORIES)
                .where(COUNTERPARTY_HISTORIES.COUNTERPARTY_ID.eq(counterpartyId)
                        .and(COUNTERPARTY_HISTORIES.NAME.likeIgnoreCase(nameTemplate)
                                .or(COUNTERPARTY_HISTORIES.FULL_NAME.likeIgnoreCase(nameTemplate))
                                .or(COUNTERPARTY_HISTORIES.ENGLISH_NAME.likeIgnoreCase(nameTemplate)))));
    }
}
