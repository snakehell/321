package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;

import java.util.Collection;

@Value
@Builder
public class UploadDocumentImportCompleteEvent {
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    boolean sendNotification;
    boolean sendIntegrationRequest;
    @Singular
    Collection<UploadEntity> uploadEntities;
}
