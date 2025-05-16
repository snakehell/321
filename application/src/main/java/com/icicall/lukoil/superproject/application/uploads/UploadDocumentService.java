package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.domain.docs.UploadDocumentHeader;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(transactionManager = "docsTransactionManager")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentService {

    UploadDocuments uploadDocuments;

    @Transactional(transactionManager = "docsTransactionManager", readOnly = true)
    public UploadDocumentDto getDocumentDtoByHeaderId(UUID id) {
        return mapDocumentToDto(uploadDocuments.getDocumentByHeader(id));
    }

    @Transactional(transactionManager = "docsTransactionManager", readOnly = true)
    public List<UploadDocumentDto> getDocumentsByEntityId(@NonNull UUID entityId) {
        return uploadDocuments.getHeadersByEntityId(entityId)
                .stream()
                .map(this::buildDocumentDtoWithEmptyContent)
                .collect(Collectors.toList());
    }

    public void save(List<UploadDocumentDto> documents) {
        for (UploadDocumentDto documentDto : documents) {
            switch (documentDto.getHeader().getState()) {
                case CREATED:
                    UploadDocumentHeaderDto headerDto  = documentDto.getHeader();
                    UploadDocumentHeader header = new UploadDocumentHeader();

                    header.setId(headerDto.getId());
                    header.setFileName(headerDto.getFileName());
                    header.setContentType(headerDto.getContentType());
                    header.setDescription(headerDto.getDescription());
                    header.setEntityId(headerDto.getEntityId());

                    if (headerDto.getDataType() != null) {
                        header.setSource(headerDto.getDataType().name());
                    }

                    header.setUsername(headerDto.getUsername());

                    UploadDocument document = new UploadDocument();
                    document.setHeader(header);
                    document.setContent(documentDto.getContent());

                    uploadDocuments.add(document);
                    break;
                case DELETED:
                    uploadDocuments.removeByHeaderId(documentDto.getHeader().getId());
                    break;
                default: {
                    //default block added for checkstyle only
                }
            }
        }
    }

    private UploadDocumentDto buildDocumentDtoWithEmptyContent(UploadDocumentHeader header) {
        return UploadDocumentDto.builder()
                .header(mapHeaderToDto(header))
                .build();
    }

    private UploadDocumentHeaderDto mapHeaderToDto(UploadDocumentHeader header) {
        return UploadDocumentHeaderDto.builder()
                .id(header.getId())
                .fileName(header.getFileName())
                .username(header.getUsername())
                .creationDate(header.getCreatedDate())
                .contentType(header.getContentType())
                .state(UploadDocumentState.UNCHANGED)
                .build();
    }

    private UploadDocumentDto mapDocumentToDto(UploadDocument document) {
        return UploadDocumentDto.builder()
                .id(document.getId())
                .header(mapHeaderToDto(document.getHeader()))
                .content(document.getContent())
                .build();
    }
}
