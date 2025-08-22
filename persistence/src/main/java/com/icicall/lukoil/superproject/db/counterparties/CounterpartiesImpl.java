package com.icicall.lukoil.superproject.db.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.Counterparties;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_ENCODING_DICTIONARIES;
import static com.icicall.lukoil.superproject.db.counterparties.CounterpartiesView.buildCondition;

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
}
