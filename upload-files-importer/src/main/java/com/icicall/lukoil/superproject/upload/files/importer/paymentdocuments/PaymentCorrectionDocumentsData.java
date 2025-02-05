package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Getter
public class PaymentCorrectionDocumentsData {
    final ShippingDocument shippingDocument;
    final Collection<PaymentDocument> paymentCorrectionDocuments;
    final Collection<PaymentDocument> updated;
    final List<UploadDocumentDto> uploadDocuments;
    @Setter
    LocalDate paymentAssignmentDate;

    public PaymentCorrectionDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), PaymentDocument.class),
                new ArrayList<>());
    }

    public PaymentCorrectionDocumentsData(ShippingDocument shippingDocument,
                                          Collection<PaymentDocument> paymentCorrectionDocuments,
                                          List<UploadDocumentDto> uploadDocuments) {
        this.shippingDocument = shippingDocument;
        this.updated = new ArrayList<>();
        this.uploadDocuments = uploadDocuments;

        this.paymentCorrectionDocuments = paymentCorrectionDocuments;
        this.paymentCorrectionDocuments.removeIf(pd -> !Boolean.TRUE.equals(pd.getTariffChanges()));
    }

    PaymentDocument find(PaymentAssignmentDocumentDto dto) {
        PaymentDocument found = paymentCorrectionDocuments.stream()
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
        PaymentDocument paymentCorrectionDocument = new PaymentDocument();
        paymentCorrectionDocument.setTariffChanges(true);
        paymentCorrectionDocument.setShippingDocument(shippingDocument);
        paymentCorrectionDocument.setDocumentTypeId(convert(dto.getDocumentTypeId()));
        return paymentCorrectionDocument;
    }

    private Integer convert(@NotNull String code) {
        return ConversionUtils.convertToInteger(code).orElse(null);
    }
}
