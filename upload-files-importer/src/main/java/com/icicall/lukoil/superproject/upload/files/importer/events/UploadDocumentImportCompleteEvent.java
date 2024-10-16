package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.Collection;

@Value
@Builder
public class UploadDocumentImportCompleteEvent {
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    @NonNull
    LocalDateTime uploadTimestamp;
    boolean sendNotification;
    boolean checkSentNotification;
    boolean sendIntegrationRequest;
    @Singular
    Collection<UploadEntity> uploadEntities;
}
