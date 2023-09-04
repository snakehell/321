package com.icicall.lukoil.superproject.application.transportationorders.paymentdocuments;

import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentService {
    PaymentDocuments paymentDocuments;

    @Transactional
    public PaymentDocument save(PaymentDocument paymentDocument) {
        return paymentDocuments.add(paymentDocument);
    }

    @Transactional
    public void remove(PaymentDocument paymentDocument) {
        paymentDocuments.remove(paymentDocument);
    }
}
