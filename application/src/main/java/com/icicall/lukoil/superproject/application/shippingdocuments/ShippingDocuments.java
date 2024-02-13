package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface ShippingDocuments {

    Optional<ShippingDocument> find(ShippingDocumentSearchCriteria searchCriteria);

    ShippingDocument get(UUID id);

    ShippingDocument add(ShippingDocument shippingDocument);

    void remove(ShippingDocument shippingDocument);

    Optional<ShippingDocument> findShippingDocumentBy(@NonNull String servicePaymentId);
}
