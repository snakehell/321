package com.icicall.lukoil.superproject.db.externalencodingdictionaries;

import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaries;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionary;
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
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.ExternalEncodingDictionaries.EXTERNAL_ENCODING_DICTIONARIES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalEncodingDictionariesImpl implements ExternalEncodingDictionaries {

    final EntityManager entityManager;
    final Jooq jooq;

    @Override
    public Collection<ExternalEncodingDictionary> getAll(
            @NonNull ExternalEncodingDictionarySearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(EXTERNAL_ENCODING_DICTIONARIES)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, ExternalEncodingDictionary.class);
    }

    @Override
    public ExternalEncodingDictionary get(@NonNull UUID id) {
        return entityManager.find(ExternalEncodingDictionary.class, id);
    }

    @Override
    @Transactional
    public ExternalEncodingDictionary add(ExternalEncodingDictionary externalEncodingDictionary) {
        return entityManager.merge(externalEncodingDictionary);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        val entity = get(id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }

    private Condition buildCondition(ExternalEncodingDictionarySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getBelonging() != null) {
            condition = condition.and(EXTERNAL_ENCODING_DICTIONARIES.BELONGING
                    .eq(searchCriteria.getBelonging().name()));
        }

        if (StringUtils.hasText(searchCriteria.getExternalCode())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getExternalCode());
            condition = condition.and(EXTERNAL_ENCODING_DICTIONARIES.EXTERNAL_CODE.likeIgnoreCase(template)
                    .or(EXTERNAL_ENCODING_DICTIONARIES.DESCRIPTION.likeIgnoreCase(template)));
        }

        if (searchCriteria.getDocumentType() != null) {
            condition = condition.and(EXTERNAL_ENCODING_DICTIONARIES.DOCUMENT_TYPE
                    .eq(searchCriteria.getDocumentType().name()));
        }

        if (searchCriteria.getDictionaryCodes() != null && !searchCriteria.getDictionaryCodes().isEmpty()) {
            condition = condition.and(EXTERNAL_ENCODING_DICTIONARIES.DICTIONARY_CODE
                    .in(searchCriteria.getDictionaryCodes()));
        }
        return condition;
    }
}
