package com.icicall.lukoil.superproject.application.externallinkeddocuments;

import com.icicall.lukoil.superproject.common.web.cargomovement.ExternalLinkedDocumentDataDto;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface ExternalLinkedDocumentsDataQuery {
    List<ExternalLinkedDocumentDataDto> perform(@NonNull UUID documentId);
}
