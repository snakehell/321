package com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import lombok.NonNull;

import java.util.Optional;

public interface ShippingDocumentEvents {

    ShippingDocumentEvent add(@NonNull ShippingDocumentEvent shippingDocumentEvent);

    boolean isExists(@NonNull String shippingDocumentExternalCode,
                     @NonNull DataType dataType,
                     @NonNull ShippingDocumentEventType eventType);

    Optional<ShippingDocumentEvent> find(@NonNull String shippingDocumentExternalCode,
                                         @NonNull DataType dataType,
                                         @NonNull ShippingDocumentEventType eventType);
}
