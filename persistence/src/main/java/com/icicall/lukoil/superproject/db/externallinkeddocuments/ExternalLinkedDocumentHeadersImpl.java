package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentHeaders;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentHeadersImpl implements ExternalLinkedDocumentHeaders {

    Jooq jooq;
    EntityManager em;

    @Override
    @Transactional
    public ExternalLinkedDocumentHeader save(ExternalLinkedDocumentHeader entity) {
        return em.merge(entity);
    }

    @Override
    public Optional<ExternalLinkedDocumentHeader> find(String documentType, @NonNull UUID documentId) {
        var query = jooq.create()
                .selectFrom(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .where(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_TYPE.eq(documentType)
                        .and(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID.eq(documentId)));

        return jooq.fetchOptional(query, ExternalLinkedDocumentHeader.class);
    }
}
