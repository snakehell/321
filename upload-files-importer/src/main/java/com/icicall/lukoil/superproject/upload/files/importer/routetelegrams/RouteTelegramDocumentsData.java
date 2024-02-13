package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Value;

import java.util.ArrayList;
import java.util.Collection;

@Value
public class RouteTelegramDocumentsData {
    ShippingDocument shippingDocument;
    Collection<RouteTelegramDocument> routeTelegramDocuments;
    Collection<RouteTelegramDocument> updated;

    public RouteTelegramDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), RouteTelegramDocument.class));
    }

    public RouteTelegramDocumentsData(ShippingDocument shippingDocument,
                                      Collection<RouteTelegramDocument> routeTelegramDocuments) {
        this.shippingDocument = shippingDocument;
        this.routeTelegramDocuments = routeTelegramDocuments;
        this.updated = new ArrayList<>();
    }

    RouteTelegramDocument find(RouteTelegramDocumentDto dto) {
        RouteTelegramDocument found = routeTelegramDocuments.stream()
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    private RouteTelegramDocument create(RouteTelegramDocumentDto dto) {
        RouteTelegramDocument routeTelegramDocument = new RouteTelegramDocument();
        routeTelegramDocument.setShippingDocument(shippingDocument);
        return routeTelegramDocument;
    }
}
