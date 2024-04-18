package com.icicall.lukoil.superproject.db.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocuments;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS_COUNTERPARTIES;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthorityDocumentsImpl implements AuthorityDocuments {
    Jooq jooq;

    @Override
    public Collection<AuthorityDocument> getAll(@NonNull AuthorityDocumentSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(AUTHORITY_DOCUMENTS)
                .join(AUTHORITIES)
                    .on(AUTHORITIES.ID.eq(AUTHORITY_DOCUMENTS.AUTHORITY_ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, AuthorityDocument.class);
    }

    private Condition buildCondition(@NonNull AuthorityDocumentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getCounterpartyId() != null) {
            condition = condition.and(exists(selectOne()
                    .from(AUTHORITY_DOCUMENTS_COUNTERPARTIES)
                    .where(AUTHORITY_DOCUMENTS_COUNTERPARTIES.COUNTERPARTY_ID.eq(searchCriteria.getCounterpartyId())
                            .and(AUTHORITY_DOCUMENTS_COUNTERPARTIES.AUTHORITY_DOCUMENT_ID
                                    .eq(AUTHORITY_DOCUMENTS.ID)))));
        }

        if (searchCriteria.getPrintedFormAuthority() != null) {
            condition = condition.and(
                    AUTHORITIES.PRINTED_FORM_AUTHORITY.eq(searchCriteria.getPrintedFormAuthority().name()));
        }

        if (searchCriteria.getDate() != null) {
            condition = condition.and(AUTHORITY_DOCUMENTS.SINCE_DATE.le(searchCriteria.getDate())
                    .and(AUTHORITY_DOCUMENTS.TILL_DATE.ge(searchCriteria.getDate())
                            .or(AUTHORITY_DOCUMENTS.TILL_DATE.isNull())));
        }

        if (searchCriteria.getResponsiblePersonId() != null) {
            condition = condition.and(AUTHORITIES.RESPONSIBLE_PERSON_ID.eq(searchCriteria.getResponsiblePersonId()));
        }

        if (searchCriteria.getDocumentType() != null) {
            condition = condition.and(AUTHORITY_DOCUMENTS.DOCUMENT_TYPE.eq(searchCriteria.getDocumentType().name()));
        }

        return condition;
    }
}
