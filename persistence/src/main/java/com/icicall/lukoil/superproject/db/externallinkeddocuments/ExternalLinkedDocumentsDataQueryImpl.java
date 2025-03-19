package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentsDataQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentsDataQueryImpl implements ExternalLinkedDocumentsDataQuery {

    Jooq jooq;

    private static final Field<String> DOCUMENT_NUMBER = field("document_number", String.class);
    private static final Field<String> DOCUMENT_POSITION_NUMBER = field("document_pos_number", String.class);
    private static final Field<String> DOCUMENT_AUTHOR = field("document_author", String.class);
    private static final Field<String> TYPE_NAME = field("type_name", String.class);
    private static final Field<LocalDateTime> MESSAGE_TIMESTAMP = field("message_timestamp", LocalDateTime.class);

    @Override
    public List<ExternalLinkedDocumentDataDto> perform(@NonNull UUID documentId) {
        val commonQuery = buildCommonQuery(documentId);
        val freightCostsQuery = buildFreightCostsQuery(documentId);

        val query = jooq.create()
                .select()
                .from(commonQuery)
                .unionAll(freightCostsQuery);

        return query.fetch(r -> ExternalLinkedDocumentDataDto.builder()
                .documentsReceivedTimestamp(r.get(MESSAGE_TIMESTAMP))
                .documentNumber(r.get(DOCUMENT_NUMBER))
                .documentPositionNumber(r.get(DOCUMENT_POSITION_NUMBER))
                .documentType(r.get(TYPE_NAME))
                .documentAuthor(r.get(DOCUMENT_AUTHOR))
                .build());
    }

    private Select<? extends Record> buildCommonQuery(@NonNull UUID documentId) {
        return select(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_NUMBER.as(DOCUMENT_NUMBER),
                      EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_POSITION_NUMBER.as(DOCUMENT_POSITION_NUMBER),
                      EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_AUTHOR.as(DOCUMENT_AUTHOR),
                      EXTERNAL_LINKED_DOCUMENT_TYPES.NAME.as(TYPE_NAME),
                      EXTERNAL_LINKED_DOCUMENT_HEADERS.MESSAGE_TIMESTAMP.as(MESSAGE_TIMESTAMP))
                .from(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .leftJoin(EXTERNAL_LINKED_DOCUMENTS)
                    .on(EXTERNAL_LINKED_DOCUMENTS.EXTERNAL_LINKED_DOCUMENT_HEADER_ID
                            .eq(EXTERNAL_LINKED_DOCUMENT_HEADERS.ID))
                .leftJoin(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_TYPE_CODE))
                .where(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID.eq(documentId));
    }

    private Select<? extends Record> buildFreightCostsQuery(@NonNull UUID documentId) {
        return select(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_NUMBER.as(DOCUMENT_NUMBER),
                      EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_POSITION_NUMBER.as(DOCUMENT_POSITION_NUMBER),
                      EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_AUTHOR.as(DOCUMENT_AUTHOR),
                      EXTERNAL_LINKED_DOCUMENT_TYPES.NAME.as(TYPE_NAME),
                      EXTERNAL_LINKED_DOCUMENT_HEADERS.MESSAGE_TIMESTAMP.as(MESSAGE_TIMESTAMP))
                .from(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .leftJoin(EXTERNAL_LINKED_DOCUMENTS)
                    .on(EXTERNAL_LINKED_DOCUMENTS.EXTERNAL_LINKED_DOCUMENT_HEADER_ID
                            .eq(EXTERNAL_LINKED_DOCUMENT_HEADERS.ID))
                .leftJoin(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(EXTERNAL_LINKED_DOCUMENTS.DOCUMENT_TYPE_CODE))
                .join(SERVICE_PAYMENTS)
                    .on(SERVICE_PAYMENTS.ID.eq(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID))
                .join(ORDER_SERVICES)
                    .on(SERVICE_PAYMENTS.ORDER_SERVICE_ID.eq(ORDER_SERVICES.ID))
                .where(ORDER_SERVICES.SHIPPING_DOCUMENT_ID.eq(documentId));
    }
}
