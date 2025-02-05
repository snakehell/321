package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocuments;
import com.icicall.lukoil.superproject.application.shippingdocuments.paymentdocuments.PaymentDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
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
public class PaymentCorrectionDocumentSaveStrategy implements EntitySaveStrategy<PaymentCorrectionDocumentsData> {
    PaymentDocumentService paymentDocumentService;
    ShippingDocuments shippingDocuments;

    @Override
    public PaymentCorrectionDocumentsData save(PaymentCorrectionDocumentsData entity,
                                               UploadResult.Builder<PaymentCorrectionDocumentsData> status) {
        ShippingDocument shippingDocument = entity.getShippingDocument();

        if (entity.getPaymentAssignmentDate() != null) {
            shippingDocument.setPaymentAssignmentDate(entity.getPaymentAssignmentDate());
            shippingDocument = shippingDocuments.add(shippingDocument);
        }

        List<PaymentDocument> updated = entity.getUpdated()
                .stream()
                .map(paymentDocumentService::save)
                .collect(Collectors.toList());

        shippingDocument.getTexts().removeAll(updated);
        shippingDocument.getTexts().addAll(updated);

        return new PaymentCorrectionDocumentsData(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class),
                entity.getUploadDocuments());
    }
}
