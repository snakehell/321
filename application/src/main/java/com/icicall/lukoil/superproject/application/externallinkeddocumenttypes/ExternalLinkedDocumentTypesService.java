package com.icicall.lukoil.superproject.application.externallinkeddocumenttypes;

import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentTypesService {
    ExternalLinkedDocumentTypes externalLinkedDocumentTypes;

    public Optional<String> findIntegrationCodeBy(@NonNull String operationCode) {
        return externalLinkedDocumentTypes.findIntegrationCodeBy(operationCode);
    }
}
