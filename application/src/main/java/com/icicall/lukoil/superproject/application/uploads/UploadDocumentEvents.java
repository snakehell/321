package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public interface UploadDocumentEvents {
    UploadDocumentEvent add(UploadDocumentEvent uploadDocumentEvent);

    List<UploadDocumentContent> getFileContent(@NotNull UUID uploadDocumentEventId);
}
