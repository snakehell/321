package com.icicall.lukoil.superproject.db.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.db.tables.ShippingDocuments;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_LINKED_DOCUMENT_HEADERS;
import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_COSTS;
import static com.icicall.lukoil.superproject.db.Tables.ORDER_SERVICES;
import static com.icicall.lukoil.superproject.db.Tables.SERVICE_PAYMENTS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;

public class FreightCostsInfoView {
    //TODO: try to get rid table param
    public static Condition buildPresenceCheckCondition(ShippingDocuments shippingDocuments,
                                                        boolean allowDeletedFreightCosts) {
        val deletedFreightCostsCondition = allowDeletedFreightCosts
                ? noCondition()
                : FREIGHT_COSTS.DELETED.isFalse();
        val freightCostsExist = exists(selectFrom(FREIGHT_COSTS)
                .where(FREIGHT_COSTS.SHIPPING_DOCUMENT_ID.eq(shippingDocuments.ID)
                        .and(deletedFreightCostsCondition)));
        val closureQuantityExists = shippingDocuments.CLOSURE_QUANTITY.isNotNull()
                .and(shippingDocuments.DELETED.isFalse());

        return freightCostsExist.or(closureQuantityExists);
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
