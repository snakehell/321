package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@Value
public class PaymentDocumentsData {
    ShippingDocument shippingDocument;
    Collection<PaymentDocument> paymentDocuments;
    Collection<PaymentDocument> updated;

    public PaymentDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument, DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class));
    }

    public PaymentDocumentsData(ShippingDocument shippingDocument, Collection<PaymentDocument> paymentDocuments) {
        this.shippingDocument = shippingDocument;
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
            return Objects.equals(paymentDocument.getDocumentTypeId(), convert(dto.getDocumentTypeId()));
        }
    }

    private PaymentDocument create(PaymentAssignmentDocumentDto dto) {
        PaymentDocument paymentDocument = new PaymentDocument();
        paymentDocument.setShippingDocument(shippingDocument);
        paymentDocument.setDocumentTypeId(convert(dto.getDocumentTypeId()));
        return paymentDocument;
    }

    private Integer convert(@NotNull String code) {
        return ConversionUtils.convertToInteger(code).orElse(null);
    }
}
