package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.paymentdocuments.PaymentDocumentService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.Document;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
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

        TransportationOrder transportationOrder = entity.getTransportationOrder();
        transportationOrder.getDocuments().removeIf(d -> d.getType() == Document.Type.PAYMENT_ASSIGNMENT);
        transportationOrder.getDocuments().addAll(updated);

        return Optional.of(new PaymentDocumentsData(transportationOrder, updated));
    }

    private Collection<PaymentDocument> buildToDelete(PaymentDocumentsData entity) {
        Collection<PaymentDocument> toDelete = new ArrayList<>(entity.getPaymentDocuments());
        toDelete.removeIf(p -> entity.getUpdated().contains(p));
        return toDelete;
    }
}
