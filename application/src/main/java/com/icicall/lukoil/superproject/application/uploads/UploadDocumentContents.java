package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UploadDocumentContents {

    UploadDocumentContent add(UploadDocumentContent fileContent);

    List<UploadDocumentContent> getFileContent(@NotNull UUID uploadDocumentEventId,
                                               Collection<ProcessingStatus.Status> statuses);
}
