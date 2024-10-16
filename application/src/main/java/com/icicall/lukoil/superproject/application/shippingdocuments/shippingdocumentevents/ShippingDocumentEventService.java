package com.icicall.lukoil.superproject.application.shippingdocuments.shippingdocumentevents;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.ShippingDocumentEventType;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentEvent;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentEventService {

    ShippingDocumentEvents shippingDocumentEvents;

    public ShippingDocumentEvent save(ShippingDocumentEvent shippingDocumentEvent) {
        return shippingDocumentEvents.add(shippingDocumentEvent);
    }

    @Transactional(readOnly = true)
    public boolean isExists(@NonNull String shippingDocumentExternalCode,
                            @NonNull DataType dataType,
                            @NonNull ShippingDocumentEventType eventType) {
        return shippingDocumentEvents.isExists(shippingDocumentExternalCode, dataType, eventType);
    }

    @Transactional(readOnly = true)
    public Optional<ShippingDocumentEvent> find(@NonNull String shippingDocumentExternalCode,
                                                @NonNull DataType dataType,
                                                @NonNull ShippingDocumentEventType eventType) {
        return shippingDocumentEvents.find(shippingDocumentExternalCode, dataType, eventType);
    }
}
