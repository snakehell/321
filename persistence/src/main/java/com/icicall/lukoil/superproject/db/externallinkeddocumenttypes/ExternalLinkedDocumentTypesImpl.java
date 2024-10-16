package com.icicall.lukoil.superproject.db.externallinkeddocumenttypes;

import com.icicall.lukoil.superproject.application.externallinkeddocumenttypes.ExternalLinkedDocumentTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentTypesImpl implements ExternalLinkedDocumentTypes {
    Jooq jooq;

    @Override
    public Optional<String> findDocumentCode(@NonNull String searchKeyword) {
        val query = jooq.create()
                .select(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE)
                .from(EXTERNAL_LINKED_DOCUMENT_TYPES)
                .where(EXTERNAL_LINKED_DOCUMENT_TYPES.SEARCH_KEYWORD.eq(searchKeyword));

        return query.fetchOptional(r -> r.get(EXTERNAL_LINKED_DOCUMENT_TYPES.CODE));
    }
}
