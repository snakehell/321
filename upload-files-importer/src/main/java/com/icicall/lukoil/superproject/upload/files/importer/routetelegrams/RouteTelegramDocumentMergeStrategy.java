package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.RouteTelegramDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteTelegramDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> {
    ApplicationEventPublisher publisher;
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(Collection<RouteTelegramDocumentDto> dto,
                      RouteTelegramDocumentsData entity,
                      Builder<RouteTelegramDocumentsData> status) {
        dto.forEach(routeTelegramDocumentDto -> {
            RouteTelegramDocument routeTelegramDocument = entity.find(routeTelegramDocumentDto);
            map(routeTelegramDocument, routeTelegramDocumentDto, status);
        });
    }

    private void map(RouteTelegramDocument routeTelegramDocument,
                     RouteTelegramDocumentDto dto,
                     Builder<RouteTelegramDocumentsData> status) {
        if (StringUtils.hasText(dto.getText())) {
            UploadDocumentDto document = buildUploadDocument(dto.getText(), buildFileName(routeTelegramDocument));
            publisher.publishEvent(new SaveUploadedFileEvent(document));

            routeTelegramDocument.setDocumentHeaderId(document.getHeader().getId());
            routeTelegramDocument.setRouteTelegramNumber(
                    routeTelegramDocument.getTransportationOrder().getRouteTelegramNumber());
        } else {
            ConversionUtils.convertToInteger(dto.getDocumentTypeId())
                    .ifPresent(routeTelegramDocument::setDocumentTypeId);

            routeTelegramDocument.setDocumentType(dto.getDocumentType());
            routeTelegramDocument.setDocumentField(dto.getDocumentField());

            ConversionUtils.convertToLocalDate(dto.getCreateDate(), dateFormatter)
                    .ifPresent(routeTelegramDocument::setCreateDate);

            ConversionUtils.convertToLocalDate(dto.getChangeDate(), dateFormatter)
                    .ifPresent(routeTelegramDocument::setModifiedDate);
        }
    }

    //TODO: refactor
    private String buildFileName(RouteTelegramDocument routeTelegramDocument) {
        return String.format("%s.txt", routeTelegramDocument.getTransportationOrder().getRouteTelegramNumber());
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text, StandardCharsets.UTF_8);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }
}
