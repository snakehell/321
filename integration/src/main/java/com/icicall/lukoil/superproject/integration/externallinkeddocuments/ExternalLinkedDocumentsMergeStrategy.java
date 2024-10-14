package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedPreviousDocumentIdSearchQuery;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocument;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentsMergeStrategy implements
        DtoMergeStrategy<ExternalLinkedDocumentsHeaderDto, ExternalLinkedDocumentHeader> {

    ResourceBundle messagesBundle;

    ExternalLinkedPreviousDocumentIdSearchQuery externalLinkedPreviousDocumentIdSearchQuery;

    @Override
    public void merge(ExternalLinkedDocumentsHeaderDto dto,
                      ExternalLinkedDocumentHeader entity,
                      Status.Builder<ExternalLinkedDocumentHeader> status) {
        entity.setMessageGuid(dto.getMessageGuid());
        entity.setMessageTimestamp(dto.getMessageTimestamp());
        entity.setMessageRequestGuid(dto.getMessageRequestGuid());
        entity.setMessageRequestTimestamp(dto.getMessageRequestTimestamp());

        String type = strip(dto.getDocumentTypePrev());

        EntityUtils.setFieldValue(ExternalLinkedDocumentsHeaderDto.Fields.documentIdPrev,
                dto.getDocumentIdPrev(),
                t -> externalLinkedPreviousDocumentIdSearchQuery.perform(dto.getDocumentIdPrev(), type),
                true,
                entity::setPreviousDocumentId,
                status,
                messagesBundle);

        entity.setPreviousDocumentType(type);
        entity.setSystemReceiver(dto.getSystemReceiver());
        entity.setSystemSender(dto.getSystemSender());

        Collection<ExternalLinkedDocument> documents = buildLinkedDocuments(dto.getExternalLinkedDocuments());

        entity.setExternalLinkedDocuments(documents);
    }

    private Collection<ExternalLinkedDocument> buildLinkedDocuments(Collection<ExternalLinkedDocumentDto> dtos) {
        return dtos.stream()
                .map(dto -> {
                    ExternalLinkedDocument doc = new ExternalLinkedDocument();
                    doc.setPreviousDocumentNumber(dto.getDocumentNumberPrev());
                    doc.setDocumentDate(dto.getDocumentDate());
                    doc.setDocumentNumber(dto.getDocumentNumber());
                    doc.setDocumentPositionNumber(dto.getDocumentNumberPos());
                    doc.setDocumentId(dto.getDocumentId());
                    doc.setDocumentExternalNumber(dto.getDocumentExtNumber());
                    doc.setDocumentTypeCode(strip(dto.getDocumentType()));
                    doc.setDocumentDate(dto.getDocumentDate());
                    doc.setDocumentCreationDate(dto.getDocumentCreationDate());
                    doc.setDocumentAuthor(dto.getDocumentAuthor());

                    return doc;
                })
                .collect(Collectors.toList());
    }
}
