package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedPreviousDocumentIdSearchQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedPreviousDocumentIdSearchQueryImpl implements ExternalLinkedPreviousDocumentIdSearchQuery {
    Jooq jooq;

    @Override
    public Optional<UUID> perform(@NonNull UUID documentId, @NonNull String typeCode) {
        val query = jooq.create()
                .select(TRANSSHIPMENT_ACTS.ID)
                .from(TRANSSHIPMENT_ACTS)
                .join(EXTERNAL_LINKED_DOCUMENT_TYPES)
                    .on(EXTERNAL_LINKED_DOCUMENT_TYPES.SEARCH_KEYWORD.eq(TRANSSHIPMENT_ACTS.OPERATION))
                .where(TRANSSHIPMENT_ACTS.ID.eq(documentId)
                        .and(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE.eq(typeCode)));

        return query.fetchOptional(TRANSSHIPMENT_ACTS.ID);
    }
}
