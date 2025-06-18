package com.icicall.lukoil.superproject.upload.files.importer.events;

import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@SuperBuilder(builderMethodName = "_builder")
public abstract class UploadDocumentImportCompleteEvent<T> {
    @NonNull
    UUID uploadDocumentEventId;
    @NonNull
    DataType dataType;
    @NonNull
    String fileName;
    @NonNull
    LocalDateTime uploadTimestamp;
    boolean sendNotification;
    boolean checkSentNotification;
    boolean sendIntegrationRequest;

    public abstract T getResults();

    /**
     * По умолчанию при загрузке файлов не определяется.
     */
    public CargoType getCargoType() {
        return null;
    }
}
