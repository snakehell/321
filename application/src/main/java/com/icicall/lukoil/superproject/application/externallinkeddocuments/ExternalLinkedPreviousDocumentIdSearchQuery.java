package com.icicall.lukoil.superproject.application.externallinkeddocuments;

import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface ExternalLinkedPreviousDocumentIdSearchQuery {
    Optional<UUID> perform(@NonNull UUID documentId, @NonNull String typeCode);
}
