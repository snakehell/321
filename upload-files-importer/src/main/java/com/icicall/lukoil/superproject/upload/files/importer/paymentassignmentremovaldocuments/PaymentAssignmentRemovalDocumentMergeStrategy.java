package com.icicall.lukoil.superproject.upload.files.importer.paymentassignmentremovaldocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentAssignmentRemovalDocument;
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
public class PaymentAssignmentRemovalDocumentMergeStrategy implements
        DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, PaymentAssignmentRemovalDocumentsData> {

    @Override
    public void merge(Collection<OrderRemovalDocumentDto> dto,
                      PaymentAssignmentRemovalDocumentsData entity,
                      UploadResult.Builder<PaymentAssignmentRemovalDocumentsData> status) {
        dto.forEach(documentDto -> {
            PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument = entity.find(documentDto);
            map(paymentAssignmentRemovalDocument, documentDto, entity);
        });
    }

    private void map(PaymentAssignmentRemovalDocument paymentAssignmentRemovalDocument,
                     OrderRemovalDocumentDto dto,
                     PaymentAssignmentRemovalDocumentsData entity) {
        if (StringUtils.hasText(dto.getText())) {
            String fileName = dto.getFileName();
            UploadDocumentDto document = buildUploadDocument(dto.getText(), fileName);
            entity.addUploadDocument(document);

            paymentAssignmentRemovalDocument.setDocumentHeaderId(document.getHeader().getId());
            paymentAssignmentRemovalDocument.setNumber(dto.getNumber());
            paymentAssignmentRemovalDocument.setModifiedDate(LocalDate.now());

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
