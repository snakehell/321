package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedPreviousDocumentIdSearchQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedPreviousDocumentIdSearchQueryImpl implements ExternalLinkedPreviousDocumentIdSearchQuery {
    Jooq jooq;

    @Override
    public Optional<UUID> perform(@NonNull UUID documentId, @NonNull String typeCode) {
        val acts = buildActsQuery(documentId, typeCode);
        val freightCosts = buildFreightCostsQuery(documentId, typeCode);
        val inventories = buildInventoriesQuery(documentId, typeCode);

        val query = jooq.create()
                .select()
                .from(acts)
                .unionAll(freightCosts)
                .unionAll(inventories);

        return query.fetchOptional(ID);
    }

    private Select<? extends Record> buildActsQuery(@NonNull UUID documentId, @NonNull String typeCode) {
        return select(TRANSSHIPMENT_ACTS.ID.as(ID))
                .from(TRANSSHIPMENT_ACTS)
                .join(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.SEARCH_KEYWORD.eq(TRANSSHIPMENT_ACTS.OPERATION))
                .where(TRANSSHIPMENT_ACTS.ID.eq(documentId)
                        .and(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(typeCode)));
    }

    private Select<? extends Record> buildFreightCostsQuery(@NonNull UUID documentId, @NonNull String typeCode) {
        return select(SERVICE_PAYMENTS.ID.as(ID))
                .from(SERVICE_PAYMENTS)
                .join(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(typeCode))
                .where(SERVICE_PAYMENTS.ID.eq(documentId));
    }

    private Select<? extends Record> buildInventoriesQuery(@NonNull UUID documentId, @NonNull String typeCode) {
        return select(INVENTORIES.ID.as(ID))
                .from(INVENTORIES)
                .join(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(typeCode))
                .where(INVENTORIES.ID.eq(documentId));
    }
}
