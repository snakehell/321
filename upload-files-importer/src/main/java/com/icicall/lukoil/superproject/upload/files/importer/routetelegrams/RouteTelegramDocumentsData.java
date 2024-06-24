package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.application.shippingdocuments.DocumentsExtractor;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Value
public class RouteTelegramDocumentsData {
    ShippingDocument shippingDocument;
    Collection<RouteTelegramDocument> routeTelegramDocuments;
    Collection<RouteTelegramDocument> updated;
    List<UploadDocumentDto> uploadDocuments;

    public RouteTelegramDocumentsData(ShippingDocument shippingDocument) {
        this(shippingDocument,
                DocumentsExtractor.get(shippingDocument.getTexts(), RouteTelegramDocument.class),
                new ArrayList<>());
    }

    public RouteTelegramDocumentsData(ShippingDocument shippingDocument,
                                      Collection<RouteTelegramDocument> routeTelegramDocuments,
                                      List<UploadDocumentDto> uploadDocuments) {
        this.shippingDocument = shippingDocument;
        this.routeTelegramDocuments = routeTelegramDocuments;
        this.updated = new ArrayList<>();
        this.uploadDocuments = uploadDocuments;
    }

    RouteTelegramDocument find(RouteTelegramDocumentDto dto) {
        RouteTelegramDocument found = routeTelegramDocuments.stream()
                .filter(pd -> Objects.equals(pd.getDocumentTypeId(), convert(dto.getDocumentTypeId())))
                .findFirst()
                .orElseGet(() -> create(dto));
        updated.add(found);
        return found;
    }

    void addUploadDocument(UploadDocumentDto uploadDocumentDto) {
        uploadDocuments.add(uploadDocumentDto);
    }

    private RouteTelegramDocument create(RouteTelegramDocumentDto dto) {
        RouteTelegramDocument routeTelegramDocument = new RouteTelegramDocument();
        routeTelegramDocument.setShippingDocument(shippingDocument);
        routeTelegramDocument.setDocumentTypeId(convert(dto.getDocumentTypeId()));
        return routeTelegramDocument;
    }

    private Integer convert(@NotNull String code) {
        return ConversionUtils.convertToInteger(code).orElse(null);
    }
}
