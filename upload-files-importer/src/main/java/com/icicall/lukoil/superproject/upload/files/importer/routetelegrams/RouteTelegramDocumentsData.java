package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.transportationorders.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.Value;

import java.util.ArrayList;
import java.util.Collection;

@Value
public class RouteTelegramDocumentsData {
    TransportationOrder transportationOrder;
    Collection<RouteTelegramDocument> routeTelegramDocuments;
    Collection<RouteTelegramDocument> updated;

    public RouteTelegramDocumentsData(TransportationOrder transportationOrder) {
        this(transportationOrder,
                DocumentsExtractor.get(transportationOrder.getDocuments(), RouteTelegramDocument.class));
    }

    public RouteTelegramDocumentsData(TransportationOrder transportationOrder,
                                      Collection<RouteTelegramDocument> routeTelegramDocuments) {
        this.transportationOrder = transportationOrder;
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
        routeTelegramDocument.setTransportationOrder(transportationOrder);
        return routeTelegramDocument;
    }
}
