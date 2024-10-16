package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.RouteTelegramDocument;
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
public class RouteTelegramDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> {

    @Override
    public void merge(Collection<RouteTelegramDocumentDto> dto,
                      RouteTelegramDocumentsData entity,
                      UploadResult.Builder<RouteTelegramDocumentsData> status) {
        dto.forEach(routeTelegramDocumentDto -> {
            RouteTelegramDocument routeTelegramDocument = entity.find(routeTelegramDocumentDto);
            map(routeTelegramDocument, routeTelegramDocumentDto, entity);
        });
    }

    private void map(RouteTelegramDocument routeTelegramDocument,
                     RouteTelegramDocumentDto dto,
                     RouteTelegramDocumentsData entity) {
        if (StringUtils.hasText(dto.getText())) {
            UploadDocumentDto document = buildUploadDocument(dto.getText(), buildFileName(routeTelegramDocument));
            entity.addUploadDocument(document);

            routeTelegramDocument.setDocumentHeaderId(document.getHeader().getId());
            routeTelegramDocument.setRouteTelegramNumber(
                    routeTelegramDocument.getShippingDocument().getRouteTelegramNumber());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
        } else {
            routeTelegramDocument.setDocumentType(dto.getDocumentType());
            routeTelegramDocument.setDocumentField(dto.getDocumentField());

            LocalDate createDate = ConversionUtils.convertUploadedToDate(dto.getCreateDate());
            if (createDate != null) {
                routeTelegramDocument.setCreateDate(createDate);
            }

            LocalDate modifiedDate = ConversionUtils.convertUploadedToDate(dto.getChangeDate());
            if (modifiedDate != null) {
                routeTelegramDocument.setModifiedDate(modifiedDate);
            }
        }
    }

    //TODO: refactor
    private String buildFileName(RouteTelegramDocument routeTelegramDocument) {
        return String.format("%s.txt", routeTelegramDocument.getShippingDocument().getRouteTelegramNumber());
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }
}
