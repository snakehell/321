package com.icicall.lukoil.superproject.upload.files.importer.orderremovaldocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderRemovalDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRemovalDocumentMergeStrategy implements
        DtoMergeStrategy<Collection<OrderRemovalDocumentDto>, OrderRemovalDocumentsData> {
    ApplicationEventPublisher publisher;

    @Override
    public void merge(Collection<OrderRemovalDocumentDto> dto,
                      OrderRemovalDocumentsData entity,
                      Builder<OrderRemovalDocumentsData> status) {
        dto.forEach(documentDto -> {
            OrderRemovalDocument routeTelegramDocument = entity.find(documentDto);
            map(routeTelegramDocument, documentDto, status);
        });
    }

    private void map(OrderRemovalDocument orderRemovalDocument,
                     OrderRemovalDocumentDto dto,
                     Builder<OrderRemovalDocumentsData> status) {
        if (StringUtils.hasText(dto.getText())) {
            String fileName = buildFileName(
                    orderRemovalDocument.getShippingDocument().getPaymentAssignmentNumber(), dto.getNumber());
            UploadDocumentDto document = buildUploadDocument(dto.getText(), fileName);
            publisher.publishEvent(new SaveUploadedFileEvent(document));

            orderRemovalDocument.setDocumentHeaderId(document.getHeader().getId());
            orderRemovalDocument.setNumber(dto.getNumber());
            orderRemovalDocument.setModifiedDate(LocalDate.now());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
        }
    }

    private String buildFileName(String paymentAssignmentNumber, String orderNumber) {
        String fileName;
        if (StringUtils.hasText(paymentAssignmentNumber)) {
            fileName = paymentAssignmentNumber;
        } else {
            fileName = orderNumber;
        }

        return fileName + "_REMOV.txt";
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text, StandardCharsets.UTF_8);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }
}
