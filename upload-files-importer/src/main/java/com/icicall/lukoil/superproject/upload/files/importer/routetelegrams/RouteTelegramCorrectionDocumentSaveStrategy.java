package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramcorrectiondocuments.RouteTelegramCorrectionDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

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
        List<RouteTelegramCorrectionDocument> updated = entity.getUpdated()
                .stream()
                .map(routeTelegramCorrectionDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeAll(updated);
        shippingDocument.getTexts().addAll(updated);

        return new RouteTelegramCorrectionDocumentsData(shippingDocument, updated, entity.getUploadDocuments());
    }
}
