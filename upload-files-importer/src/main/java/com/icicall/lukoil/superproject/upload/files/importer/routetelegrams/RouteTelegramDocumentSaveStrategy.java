package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.routetelegramdocuments.RouteTelegramDocumentService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.Document;
import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramDocumentSaveStrategy implements EntitySaveStrategy<RouteTelegramDocumentsData> {
    RouteTelegramDocumentService routeTelegramDocumentService;

    @Override
    public Optional<RouteTelegramDocumentsData> save(RouteTelegramDocumentsData entity,
                                                     Status.Builder<RouteTelegramDocumentsData> status) {
        buildToDelete(entity).forEach(routeTelegramDocumentService::remove);

        List<RouteTelegramDocument> updated = entity.getUpdated()
                .stream()
                .map(routeTelegramDocumentService::save)
                .collect(Collectors.toList());

        TransportationOrder transportationOrder = entity.getTransportationOrder();
        transportationOrder.getDocuments().removeIf(d -> d.getType() == Document.Type.ROUTE_TELEGRAM);
        transportationOrder.getDocuments().addAll(updated);

        return Optional.of(new RouteTelegramDocumentsData(transportationOrder, updated));
    }

    private Collection<RouteTelegramDocument> buildToDelete(RouteTelegramDocumentsData entity) {
        Collection<RouteTelegramDocument> toDelete = new ArrayList<>(entity.getRouteTelegramDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
