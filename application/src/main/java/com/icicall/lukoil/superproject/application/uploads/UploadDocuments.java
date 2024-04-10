package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.domain.docs.UploadDocumentHeader;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface UploadDocuments {
    void add(UploadDocument document);

    void removeByHeaderId(UUID headerId);

    boolean isExists(UUID headerId);

    UploadDocument getDocumentByHeader(UUID headerId);

    List<UploadDocumentHeader> getHeadersByEntityId(@NonNull UUID entityId);
}
