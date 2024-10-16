package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Value
public class OrderRemovalDocumentsData {
    ShippingDocument shippingDocument;
    Collection<OrderRemovalDocument> documents;
    Collection<OrderRemovalDocument> updated;
    List<UploadDocumentDto> uploadDocuments;
    @Getter(AccessLevel.PACKAGE)
    List<String> texts;

    public OrderRemovalDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), OrderRemovalDocument.class),
                new ArrayList<>(),
                new ArrayList<>());
    }

    public OrderRemovalDocumentsData(ShippingDocument shippingDocument,
                                     Collection<OrderRemovalDocument> documents,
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

    OrderRemovalDocument find(OrderRemovalDocumentDto dto) {
        OrderRemovalDocument found = documents.stream()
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

    private OrderRemovalDocument create(OrderRemovalDocumentDto dto) {
        OrderRemovalDocument document = new OrderRemovalDocument();
        document.setShippingDocument(shippingDocument);
        document.setCreateDate(LocalDate.now());

        return document;
    }
}
