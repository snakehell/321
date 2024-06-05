package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Value;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;

@Value
public class OrderRemovalDocumentsData {
    ShippingDocument shippingDocument;
    Collection<OrderRemovalDocument> documents;
    Collection<OrderRemovalDocument> updated;

    public OrderRemovalDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), OrderRemovalDocument.class));
    }

    public OrderRemovalDocumentsData(ShippingDocument shippingDocument,
                                     Collection<OrderRemovalDocument> documents) {
        this.shippingDocument = shippingDocument;
        this.documents = documents;
        this.updated = new ArrayList<>();
    }

    OrderRemovalDocument find(OrderRemovalDocumentDto dto) {
        OrderRemovalDocument found = documents.stream()
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    private OrderRemovalDocument create(OrderRemovalDocumentDto dto) {
        OrderRemovalDocument document = new OrderRemovalDocument();
        document.setShippingDocument(shippingDocument);
        document.setCreateDate(LocalDate.now());

        return document;
    }
}
