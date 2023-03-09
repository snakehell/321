package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.domain.docs.UploadDocumentHeader;

import java.util.List;
import java.util.UUID;

public interface UploadDocuments {
    void add(UploadDocument document);

    void removeByHeaderId(UUID headerId);

    List<UploadDocumentHeader> getHeaders(UUID entityId);

    UploadDocument getDocumentByHeader(UUID headerId);
}
