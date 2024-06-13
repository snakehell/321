package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.shippingdocuments.routetelegramcorrectiondocuments.RouteTelegramCorrectionDocumentService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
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
public class RouteTelegramCorrectionDocumentSaveStrategy
        implements EntitySaveStrategy<RouteTelegramCorrectionDocumentsData> {
    RouteTelegramCorrectionDocumentService routeTelegramCorrectionDocumentService;

    @Override
    public Optional<RouteTelegramCorrectionDocumentsData> save(RouteTelegramCorrectionDocumentsData entity,
                                                     Status.Builder<RouteTelegramCorrectionDocumentsData> status) {
        buildToDelete(entity).forEach(routeTelegramCorrectionDocumentService::remove);

        List<RouteTelegramCorrectionDocument> updated = entity.getUpdated()
                .stream()
                .map(routeTelegramCorrectionDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.ROUTE_TELEGRAM);
        shippingDocument.getTexts().addAll(updated);

        return Optional.of(
                new RouteTelegramCorrectionDocumentsData(shippingDocument, updated, entity.getUploadDocuments()));
    }

    private Collection<RouteTelegramCorrectionDocument> buildToDelete(RouteTelegramCorrectionDocumentsData entity) {
        Collection<RouteTelegramCorrectionDocument> toDelete = new ArrayList<>(entity.getDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
