package com.icicall.lukoil.superproject.application.externallinkeddocumenttypes;

import lombok.NonNull;

import java.util.Optional;

public interface ExternalLinkedDocumentTypes {

    Optional<String> findIntegrationCodeBy(@NonNull String operationCode);
}
