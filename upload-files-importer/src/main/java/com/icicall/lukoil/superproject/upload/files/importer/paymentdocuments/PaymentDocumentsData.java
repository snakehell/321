package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.transportationorders.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@Value
public class PaymentDocumentsData {
    TransportationOrder transportationOrder;
    Collection<PaymentDocument> paymentDocuments;
    Collection<PaymentDocument> updated;

    public PaymentDocumentsData(TransportationOrder transportationOrder) {
        this(transportationOrder, DocumentsExtractor.get(transportationOrder.getDocuments(), PaymentDocument.class));
    }

    public PaymentDocumentsData(TransportationOrder transportationOrder, Collection<PaymentDocument> paymentDocuments) {
        this.transportationOrder = transportationOrder;
        this.paymentDocuments = paymentDocuments;
        this.updated = new ArrayList<>();
    }

    PaymentDocument find(PaymentAssignmentDocumentDto dto) {
        PaymentDocument found = paymentDocuments.stream()
                .filter(pd -> filter(pd, dto))
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    private boolean filter(PaymentDocument paymentDocument, PaymentAssignmentDocumentDto dto) {
        if (StringUtils.hasText(dto.getText())) {
            return Objects.equals(paymentDocument.getDocumentField(), dto.getLineNumber().toString());
        } else {
            return Objects.equals(
                    paymentDocument.getPaymentAssignmentOrderNumber(), convert(dto.getPaymentAssignmentOrderNumber()));
        }
    }

    private PaymentDocument create(PaymentAssignmentDocumentDto dto) {
        PaymentDocument paymentDocument = new PaymentDocument();
        paymentDocument.setTransportationOrder(transportationOrder);
        paymentDocument.setPaymentAssignmentOrderNumber(convert(dto.getPaymentAssignmentOrderNumber()));
        return paymentDocument;
    }

    private Integer convert(@NotNull String code) {
        return ConversionUtils.convertToInteger(code).orElse(null);
    }
}
