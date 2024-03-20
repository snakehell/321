package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.Value;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@Value
public class RouteTelegramCorrectionDocumentsData {
    ShippingDocument shippingDocument;
    Collection<RouteTelegramCorrectionDocument> documents;
    Collection<RouteTelegramCorrectionDocument> updated;

    public RouteTelegramCorrectionDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), RouteTelegramCorrectionDocument.class));
    }

    public RouteTelegramCorrectionDocumentsData(ShippingDocument shippingDocument,
                                                Collection<RouteTelegramCorrectionDocument> documents) {
        this.shippingDocument = shippingDocument;
        this.documents = documents;
        this.updated = new ArrayList<>();
    }

    RouteTelegramCorrectionDocument find(RouteTelegramCorrectionDocumentDto dto) {
        RouteTelegramCorrectionDocument found = documents.stream()
                .filter(d -> Objects.equals(dto.getNumber(), d.getNumber()))
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    private RouteTelegramCorrectionDocument create(RouteTelegramCorrectionDocumentDto dto) {
        RouteTelegramCorrectionDocument document = new RouteTelegramCorrectionDocument();
        document.setShippingDocument(shippingDocument);
        return document;
    }
}
