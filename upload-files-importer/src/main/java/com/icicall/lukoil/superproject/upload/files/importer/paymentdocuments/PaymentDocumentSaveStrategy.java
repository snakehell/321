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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentSaveStrategy implements EntitySaveStrategy<PaymentDocumentsData> {
    PaymentDocumentService paymentDocumentService;
    ShippingDocuments shippingDocuments;

    @Override
    public PaymentDocumentsData save(PaymentDocumentsData entity, UploadResult.Builder<PaymentDocumentsData> status) {
        ShippingDocument shippingDocument = entity.getShippingDocument();

        if (entity.getPaymentAssignmentDate() != null) {
            //TODO: refactor
            boolean tariffChangesExists = DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class)
                    .stream()
                    .anyMatch(d -> Boolean.TRUE.equals(d.getTariffChanges()));
            if (!tariffChangesExists) {
                shippingDocument.setPaymentAssignmentDate(entity.getPaymentAssignmentDate());
                shippingDocument = shippingDocuments.add(shippingDocument);
            }
        }

        buildToDelete(entity).forEach(paymentDocumentService::remove);

        List<PaymentDocument> updated = entity.getUpdated()
                .stream()
                .map(paymentDocumentService::save)
                .collect(Collectors.toList());

        shippingDocument.getTexts().removeIf(d -> entity.getPaymentDocuments().contains(d));
        shippingDocument.getTexts().addAll(updated);

        return new PaymentDocumentsData(shippingDocument, updated, entity.getUploadDocuments());
    }

    private Collection<PaymentDocument> buildToDelete(PaymentDocumentsData entity) {
        Collection<PaymentDocument> toDelete = new ArrayList<>(entity.getPaymentDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
