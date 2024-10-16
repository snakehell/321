package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRemovalDocumentMergeStrategy implements
        DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> {

    @Override
    public void merge(Collection<OrderRemovalDocumentDto> dto,
                      OrderRemovalDocumentsData entity,
                      UploadResult.Builder<OrderRemovalDocumentsData> status) {
        dto.forEach(documentDto -> {
            OrderRemovalDocument orderRemovalDocument = entity.find(documentDto);
            map(orderRemovalDocument, documentDto, entity);
        });
    }

    private void map(OrderRemovalDocument orderRemovalDocument,
                     OrderRemovalDocumentDto dto,
                     OrderRemovalDocumentsData entity) {
        if (StringUtils.hasText(dto.getText())) {
            String fileName = dto.getFileName();
            UploadDocumentDto document = buildUploadDocument(dto.getText(), fileName);
            entity.addUploadDocument(document);

            orderRemovalDocument.setDocumentHeaderId(document.getHeader().getId());
            orderRemovalDocument.setNumber(dto.getNumber());
            orderRemovalDocument.setModifiedDate(LocalDate.now());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
            entity.addText(dto.getText());
        }
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }
}
