package com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.paymentassignmentremovaldocuments.PaymentAssignmentRemovalDocumentService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;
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
public class PaymentAssignmentRemovalDocumentSaveStrategy implements
        EntitySaveStrategy<PaymentAssignmentRemovalDocumentsData> {
    PaymentAssignmentRemovalDocumentService paymentAssignmentRemovalDocumentService;

    @Override
    public PaymentAssignmentRemovalDocumentsData save(PaymentAssignmentRemovalDocumentsData entity,
                                                      Builder<PaymentAssignmentRemovalDocumentsData> status) {
        buildToDelete(entity).forEach(paymentAssignmentRemovalDocumentService::remove);

        List<PaymentAssignmentRemovalDocument> updated = entity.getUpdated()
                .stream()
                .map(paymentAssignmentRemovalDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.PAYMENT_ASSIGNMENT_REMOVAL);
        shippingDocument.getTexts().addAll(updated);

        return new PaymentAssignmentRemovalDocumentsData(shippingDocument,
                updated,
                entity.getUploadDocuments(),
                entity.getTexts());
    }

    private Collection<PaymentAssignmentRemovalDocument> buildToDelete(PaymentAssignmentRemovalDocumentsData entity) {
        Collection<PaymentAssignmentRemovalDocument> toDelete = new ArrayList<>(entity.getDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
