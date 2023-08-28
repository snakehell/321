package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.docs.UploadDocument;

import java.util.UUID;

public interface UploadDocuments {
    void add(UploadDocument document);

    void removeByHeaderId(UUID headerId);

    boolean isExists(UUID headerId);

    UploadDocument getDocumentByHeader(UUID headerId);
}
