package com.icicall.lukoil.superproject.db.shippingdocuments.shippingdocumentevents;

import com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents.ShippingDocumentEvents;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType.INTEGRATION_REQUEST;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENT_EVENTS;
import static com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent.EventStatus.ACTIVE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentEventsImpl implements ShippingDocumentEvents {
    EntityManager entityManager;
    Jooq jooq;

    @Transactional
    @Override
    public ShippingDocumentEvent add(@NonNull ShippingDocumentEvent shippingDocumentEvent) {
        return entityManager.merge(shippingDocumentEvent);
    }

    @Override
    public boolean isExists(@NonNull String shippingDocumentExternalCode,
                            @NonNull DataType dataType,
                            @NonNull ShippingDocumentEventType eventType) {
        val query = jooq.create()
                .selectFrom(SHIPPING_DOCUMENT_EVENTS)
                .where(SHIPPING_DOCUMENT_EVENTS.SHIPPING_DOCUMENT_EXTERNAL_CODE
                        .equalIgnoreCase(shippingDocumentExternalCode)
                        .and(SHIPPING_DOCUMENT_EVENTS.DATA_TYPE.eq(dataType.name()))
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_TYPE.eq(eventType.name()))
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_STATUS.eq(ACTIVE.name())));
        return jooq.create().fetchExists(query);
    }

    @Override
    public Optional<ShippingDocumentEvent> find(@NonNull String shippingDocumentExternalCode,
                                                @NonNull DataFlow dataFlow) {
        val query = jooq.create()
                .selectFrom(SHIPPING_DOCUMENT_EVENTS)
                .where(SHIPPING_DOCUMENT_EVENTS.SHIPPING_DOCUMENT_EXTERNAL_CODE
                        .equalIgnoreCase(shippingDocumentExternalCode)
                        .and(SHIPPING_DOCUMENT_EVENTS.DATA_FLOW.eq(dataFlow.name()))
                        .and(SHIPPING_DOCUMENT_EVENTS.EVENT_TYPE.eq(INTEGRATION_REQUEST.name())));
        return jooq.fetchOptional(query, ShippingDocumentEvent.class);
    }
}
