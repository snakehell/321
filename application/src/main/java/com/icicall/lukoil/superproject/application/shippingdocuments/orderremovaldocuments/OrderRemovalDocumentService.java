package com.icicall.lukoil.superproject.application.shippingdocuments.orderremovaldocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRemovalDocumentService {
    OrderRemovalDocuments orderRemovalDocuments;

    @Transactional
    public OrderRemovalDocument save(OrderRemovalDocument orderRemovalDocument) {
        return orderRemovalDocuments.add(orderRemovalDocument);
    }

    @Transactional
    public void remove(OrderRemovalDocument orderRemovalDocument) {
        orderRemovalDocuments.remove(orderRemovalDocument);
    }
}
