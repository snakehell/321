package com.icicall.lukoil.superproject.application.shippingdocuments.orderremovaldocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;

public interface OrderRemovalDocuments {

    OrderRemovalDocument add(OrderRemovalDocument orderRemovalDocument);

    void remove(OrderRemovalDocument orderRemovalDocument);
}
