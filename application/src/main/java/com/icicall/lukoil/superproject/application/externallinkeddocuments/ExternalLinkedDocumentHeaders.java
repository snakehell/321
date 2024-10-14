package com.icicall.lukoil.superproject.application.externallinkeddocuments;

import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;

import java.util.Optional;
import java.util.UUID;

public interface ExternalLinkedDocumentHeaders {
    ExternalLinkedDocumentHeader save(ExternalLinkedDocumentHeader document);

    Optional<ExternalLinkedDocumentHeader> find(String documentType, UUID documentId);
}
