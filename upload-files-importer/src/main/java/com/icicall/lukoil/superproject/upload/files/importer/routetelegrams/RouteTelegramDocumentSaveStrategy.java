package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramdocuments.RouteTelegramDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramDocumentSaveStrategy implements EntitySaveStrategy<RouteTelegramDocumentsData> {
    RouteTelegramDocumentService routeTelegramDocumentService;

    @Override
    public RouteTelegramDocumentsData save(RouteTelegramDocumentsData entity,
                                           UploadResult.Builder<RouteTelegramDocumentsData> status) {
        buildToDelete(entity).forEach(routeTelegramDocumentService::remove);

        List<RouteTelegramDocument> updated = entity.getUpdated()
                .stream()
                .map(routeTelegramDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.ROUTE_TELEGRAM);
        shippingDocument.getTexts().addAll(updated);

        return new RouteTelegramDocumentsData(shippingDocument, updated, entity.getUploadDocuments());
    }

    private Collection<RouteTelegramDocument> buildToDelete(RouteTelegramDocumentsData entity) {
        Collection<RouteTelegramDocument> toDelete = new ArrayList<>(entity.getRouteTelegramDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
