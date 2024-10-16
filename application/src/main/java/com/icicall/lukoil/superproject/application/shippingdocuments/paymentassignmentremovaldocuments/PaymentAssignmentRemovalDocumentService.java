package com.icicall.lukoil.superproject.application.shippingdocuments.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentRemovalDocumentService {
    PaymentAssignmentRemovalDocuments paymentAssignmentRemovalDocuments;

    @Transactional
    public PaymentAssignmentRemovalDocument save(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument) {
        return paymentAssignmentRemovalDocuments.add(paymentAssignmentRemovalDocument);
    }

    @Transactional
    public void remove(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument) {
        paymentAssignmentRemovalDocuments.remove(paymentAssignmentRemovalDocument);
    }
}
