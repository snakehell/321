package com.icicall.lukoil.superproject.common.uploads.filescontent;

import java.time.LocalDateTime;
import java.util.UUID;

public interface UploadDocumentContentDto {
    /**
     * ID.
     */
    UUID getId();

    void setId(UUID id);

    /**
     * Номер строки в файле.
     */
    Integer getLineNumber();

    void setLineNumber(Integer lineNumber);

    /**
     * Статус обработки.
     */
    Status getProcessingStatus();

    void setProcessingStatus(Status status);

    /**
     * Время обработки.
     */
    LocalDateTime getProcessingTimestamp();

    void setProcessingTimestamp(LocalDateTime processingTimestamp);

    /**
     * Описание результата обработки.
     */
    String getProcessingDescription();

    void setProcessingDescription(String processingDescription);

    /**
     * Наименование загруженного файла (данные события загрузки файлов).
     */
    String getFileName();

    void setFileName(String fileName);

    /**
     * ID заголовка сохраненного файла (бд docs, данные события загрузки файлов).
     */
    UUID getUploadDocumentHeaderId();

    void setUploadDocumentHeaderId(UUID uploadDocumentHeaderId);

    enum Status {
        UPLOAD_FAILED,
        UPLOADED,
        FAILED,
        PROCESSED
    }
}
