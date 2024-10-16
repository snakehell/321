package com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Value
public class PaymentAssignmentRemovalDocumentsData {
    ShippingDocument shippingDocument;
    Collection<PaymentAssignmentRemovalDocument> documents;
    Collection<PaymentAssignmentRemovalDocument> updated;
    List<UploadDocumentDto> uploadDocuments;
    @Getter(AccessLevel.PACKAGE)
    List<String> texts;

    public PaymentAssignmentRemovalDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), PaymentAssignmentRemovalDocument.class),
                new ArrayList<>(),
                new ArrayList<>());
    }

    public PaymentAssignmentRemovalDocumentsData(ShippingDocument shippingDocument,
                                                 Collection<PaymentAssignmentRemovalDocument> documents,
                                                 List<UploadDocumentDto> uploadDocuments,
                                                 List<String> texts) {
        this.shippingDocument = shippingDocument;
        this.documents = documents;
        this.updated = new ArrayList<>();
        this.uploadDocuments = uploadDocuments;
        this.texts = texts;
    }

    public String getDescription() {
        if (texts.isEmpty()) {
            return null;
        }
        return StringUtils.join(System.lineSeparator(), texts);
    }

    PaymentAssignmentRemovalDocument find(OrderRemovalDocumentDto dto) {
        PaymentAssignmentRemovalDocument found = documents.stream()
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    void addUploadDocument(UploadDocumentDto uploadDocumentDto) {
        uploadDocuments.add(uploadDocumentDto);
    }

    void addText(String text) {
        texts.add(text);
    }

    private PaymentAssignmentRemovalDocument create(OrderRemovalDocumentDto dto) {
        PaymentAssignmentRemovalDocument document = new PaymentAssignmentRemovalDocument();
        document.setShippingDocument(shippingDocument);
        document.setCreateDate(LocalDate.now());

        return document;
    }
}
