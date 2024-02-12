package com.icicall.lukoil.superproject.db.shippingdocuments;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.INTEGRATION_REQUEST_ENTITIES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequestedShippingDocumentFindQueryImpl implements RequestedEntitiesFindQuery<ShippingDocument> {
    Jooq jooq;

    @Override
    public Collection<ShippingDocument> perform(UUID integrationRequestId) {
        val query = jooq.create()
                .select(SHIPPING_DOCUMENTS.asterisk())
                .from(SHIPPING_DOCUMENTS)
                .join(INTEGRATION_REQUEST_ENTITIES)
                    .on(INTEGRATION_REQUEST_ENTITIES.ENTITY_ID.eq(SHIPPING_DOCUMENTS.ID.cast(String.class)))
                .where(INTEGRATION_REQUEST_ENTITIES.INTEGRATION_REQUEST_ID.eq(integrationRequestId));
        return jooq.fetch(query, ShippingDocument.class);
    }
}
