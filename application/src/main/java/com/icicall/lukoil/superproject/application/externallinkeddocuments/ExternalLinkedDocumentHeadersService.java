package com.icicall.lukoil.superproject.application.externallinkeddocuments;

import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentHeadersService {
    ExternalLinkedDocumentHeaders externalLinkedDocumentHeaders;
    ExternalLinkedDocumentsDataQuery externalLinkedDocumentsDataQuery;

    @Transactional
    public ExternalLinkedDocumentHeader save(ExternalLinkedDocumentHeader entity) {
        return externalLinkedDocumentHeaders.save(entity);
    }

    public Optional<ExternalLinkedDocumentHeader> find(String documentType, UUID documentId) {
        return externalLinkedDocumentHeaders.find(documentType, documentId);
    }

    public List<ExternalLinkedDocumentDataDto> getExternalLinkedDocumentsData(@NonNull UUID documentId) {
        return externalLinkedDocumentsDataQuery.perform(documentId);
    }
}
