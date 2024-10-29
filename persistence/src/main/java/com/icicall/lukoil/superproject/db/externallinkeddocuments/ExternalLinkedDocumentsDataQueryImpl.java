package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentsDataQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentsDataQueryImpl implements ExternalLinkedDocumentsDataQuery {

    Jooq jooq;

    @Override
    public List<ExternalLinkedDocumentDataDto> perform(@NonNull UUID documentId) {
        val query = jooq.create()
                .select(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_NUMBER,
                        EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_POSITION_NUMBER,
                        EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_AUTHOR,
                        EXTERNAL_LINKED_DOCUMENT_TYPES.NAME)
                .from(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .join(EXTERNAL_LINKED_DOCUMENTS)
                    .on(EXTERNAL_LINKED_DOCUMENTS.EXTERNAL_LINKED_DOCUMENT_HEADER_ID
                            .eq(EXTERNAL_LINKED_DOCUMENT_HEADERS.ID))
                .leftJoin(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_TYPE_CODE))
                .where(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID.eq(documentId));

        return query.fetch(r -> ExternalLinkedDocumentDataDto.builder()
                .documentNumber(r.get(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_NUMBER))
                .documentPositionNumber(r.get(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_POSITION_NUMBER))
                .documentType(r.get(EXTERNAL_LINKED_DOCUMENT_TYPES.NAME))
                .documentAuthor(r.get(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_AUTHOR))
                .build());
    }
}
