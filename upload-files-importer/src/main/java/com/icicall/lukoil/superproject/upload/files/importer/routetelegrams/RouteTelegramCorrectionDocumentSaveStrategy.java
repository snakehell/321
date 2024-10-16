package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramcorrectiondocuments.RouteTelegramCorrectionDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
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
public class RouteTelegramCorrectionDocumentSaveStrategy
        implements EntitySaveStrategy<RouteTelegramCorrectionDocumentsData> {
    RouteTelegramCorrectionDocumentService routeTelegramCorrectionDocumentService;

    @Override
    public RouteTelegramCorrectionDocumentsData save(RouteTelegramCorrectionDocumentsData entity,
                                                     Builder<RouteTelegramCorrectionDocumentsData> status) {
        buildToDelete(entity).forEach(routeTelegramCorrectionDocumentService::remove);

        List<RouteTelegramCorrectionDocument> updated = entity.getUpdated()
                .stream()
                .map(routeTelegramCorrectionDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.ROUTE_TELEGRAM);
        shippingDocument.getTexts().addAll(updated);

        return new RouteTelegramCorrectionDocumentsData(shippingDocument, updated, entity.getUploadDocuments());
    }

    private Collection<RouteTelegramCorrectionDocument> buildToDelete(RouteTelegramCorrectionDocumentsData entity) {
        Collection<RouteTelegramCorrectionDocument> toDelete = new ArrayList<>(entity.getDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
