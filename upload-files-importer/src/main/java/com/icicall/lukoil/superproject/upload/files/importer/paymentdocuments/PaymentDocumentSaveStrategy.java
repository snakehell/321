package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.shippingdocuments.paymentdocuments.PaymentDocumentService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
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
public class PaymentDocumentSaveStrategy implements EntitySaveStrategy<PaymentDocumentsData> {
    PaymentDocumentService paymentDocumentService;

    @Override
    public Optional<PaymentDocumentsData> save(PaymentDocumentsData entity,
                                               Status.Builder<PaymentDocumentsData> status) {
        buildToDelete(entity).forEach(paymentDocumentService::remove);

        List<PaymentDocument> updated = entity.getUpdated()
                .stream()
                .map(paymentDocumentService::save)
                .collect(Collectors.toList());

        ShippingDocument shippingDocument = entity.getShippingDocument();
        shippingDocument.getTexts().removeIf(d -> d.getType() == DocumentText.Type.PAYMENT_ASSIGNMENT);
        shippingDocument.getTexts().addAll(updated);

        return Optional.of(new PaymentDocumentsData(shippingDocument, updated, entity.getUploadDocuments()));
    }

    private Collection<PaymentDocument> buildToDelete(PaymentDocumentsData entity) {
        Collection<PaymentDocument> toDelete = new ArrayList<>(entity.getPaymentDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
