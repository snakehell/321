package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.db.tables.ShippingDocuments;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;
import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_COSTS;
import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

public class FreightCostsInfoView {
    public static Condition buildPresenceCheckCondition(Field<Boolean> freightCostsExist,
                                                        ShippingDocuments shippingDocuments) {
        return buildPresenceCheckCondition(freightCostsExist, inline(false), shippingDocuments);
    }

    //TODO: try to get rid table param
    public static Condition buildPresenceCheckCondition(Field<Boolean> freightCostsExist,
                                                        Field<Boolean> freightCostsDeleted,
                                                        ShippingDocuments shippingDocuments) {
        val closureQuantityExists = shippingDocuments.CLOSURE_QUANTITY.isNotNull()
                .and(shippingDocuments.DELETED.isFalse());

        return (freightCostsExist.isTrue().and(freightCostsDeleted.isFalse()))
                .or(freightCostsExist.isFalse().and(closureQuantityExists));
    }

    public static Select<? extends Record> buildPresenceCheckQuery(@NonNull Field<UUID> shippingDocumentId,
                                                                   @NonNull Field<Boolean> freightCostsExist) {
        return buildPresenceCheckQuery(shippingDocumentId, freightCostsExist, null);
    }

    public static Select<? extends Record> buildPresenceCheckQuery(@NonNull Field<UUID> shippingDocumentId,
                                                                   @NonNull Field<Boolean> freightCostsExist,
                                                                   Field<Boolean> freightCostsDeleted) {
        Collection<Field<?>> fields = new ArrayList<>();
        fields.add(field(count().gt(0)).as(freightCostsExist));

        if (freightCostsDeleted != null) {
            fields.add(boolAnd(FREIGHT_COSTS.DELETED).as(freightCostsDeleted));
        }

        return select(fields)
                .from(FREIGHT_COSTS)
                .where(FREIGHT_COSTS.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId));
    }

    public static Select<? extends Record> checkFreightCostsExternalLinkedDocumentsExist(Field<UUID> shippingDocumentId,
                                                                                         boolean onlyHeaders) {
        Condition checkDocumentsCondition = onlyHeaders
                ? noCondition()
                : EXTERNAL_LINKED_DOCUMENTS.ID.isNotNull();

        return selectOne()
                .from(EXTERNAL_LINKED_DOCUMENT_HEADERS)
                .join(SERVICE_PAYMENTS)
                    .on(EXTERNAL_LINKED_DOCUMENT_HEADERS.PREVIOUS_DOCUMENT_ID.eq(SERVICE_PAYMENTS.ID))
                .join(ORDER_SERVICES).on(ORDER_SERVICES.ID.eq(SERVICE_PAYMENTS.ORDER_SERVICE_ID))
                .leftJoin(EXTERNAL_LINKED_DOCUMENTS)
                    .on(EXTERNAL_LINKED_DOCUMENT_HEADERS.ID.eq(
                            EXTERNAL_LINKED_DOCUMENTS.EXTERNAL_LINKED_DOCUMENT_HEADER_ID))
                .where(ORDER_SERVICES.SHIPPING_DOCUMENT_ID.eq(shippingDocumentId)
                        .and(checkDocumentsCondition));
    }
}
