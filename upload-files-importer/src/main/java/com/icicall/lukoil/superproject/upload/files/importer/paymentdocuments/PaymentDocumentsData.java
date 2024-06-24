package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Value
public class PaymentDocumentsData {
    ShippingDocument shippingDocument;
    Collection<PaymentDocument> paymentDocuments;
    Collection<PaymentDocument> updated;
    List<UploadDocumentDto> uploadDocuments;

    public PaymentDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class),
                new ArrayList<>());
    }

    public PaymentDocumentsData(ShippingDocument shippingDocument,
                                Collection<PaymentDocument> paymentDocuments,
                                List<UploadDocumentDto> uploadDocuments) {
        this.shippingDocument = shippingDocument;
        this.paymentDocuments = paymentDocuments;
        this.updated = new ArrayList<>();
        this.uploadDocuments = uploadDocuments;
    }

    PaymentDocument find(PaymentAssignmentDocumentDto dto) {
        PaymentDocument found = paymentDocuments.stream()
                .filter(pd -> Objects.equals(pd.getDocumentTypeId(), convert(dto.getDocumentTypeId())))
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    void addUploadDocument(UploadDocumentDto uploadDocumentDto) {
        uploadDocuments.add(uploadDocumentDto);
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
