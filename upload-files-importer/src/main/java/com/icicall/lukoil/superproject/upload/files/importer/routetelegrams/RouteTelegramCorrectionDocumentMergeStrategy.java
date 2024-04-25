package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramCorrectionDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramCorrectionDocumentMergeStrategy implements
        DtoMergeStrategy<Collection<RouteTelegramCorrectionDocumentDto>, RouteTelegramCorrectionDocumentsData> {
    ApplicationEventPublisher publisher;
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(Collection<RouteTelegramCorrectionDocumentDto> dto,
                      RouteTelegramCorrectionDocumentsData entity,
                      Builder<RouteTelegramCorrectionDocumentsData> status) {
        dto.forEach(documentDto -> {
            RouteTelegramCorrectionDocument routeTelegramDocument = entity.find(documentDto);
            map(routeTelegramDocument, documentDto, status);
        });
    }

    private void map(RouteTelegramCorrectionDocument routeTelegramCorrectionDocument,
                     RouteTelegramCorrectionDocumentDto dto,
                     Builder<RouteTelegramCorrectionDocumentsData> status) {
        if (StringUtils.hasText(dto.getText())) {
            UploadDocumentDto document = buildUploadDocument(dto.getText(), dto.getNumber() + ".txt");
            publisher.publishEvent(new SaveUploadedFileEvent(document));

            routeTelegramCorrectionDocument.setDocumentHeaderId(document.getHeader().getId());
            routeTelegramCorrectionDocument.setNumber(dto.getNumber());
            routeTelegramCorrectionDocument.setCreateDate(ConversionUtils.convertUploadedToDate(dto.getCreateDate()));
            routeTelegramCorrectionDocument.setModifiedDate(LocalDate.now());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
        }
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text, StandardCharsets.UTF_8);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }
}
