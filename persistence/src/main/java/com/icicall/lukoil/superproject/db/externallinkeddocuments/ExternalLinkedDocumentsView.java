package com.icicall.lukoil.superproject.db.externallinkeddocuments;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;
import static org.jooq.impl.DSL.selectOne;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExternalLinkedDocumentsView {

    public static Select<? extends Record> checkExternalLinkedDocumentsExists(@NonNull Field<UUID> id) {
        return selectOne()
                .from(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .where(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID.eq(id));
    }
}
