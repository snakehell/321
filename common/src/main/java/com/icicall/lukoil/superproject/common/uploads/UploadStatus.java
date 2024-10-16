package com.icicall.lukoil.superproject.common.uploads;

public enum UploadStatus {
    PARSING_ERROR,
    PARSED,
    PROCESSING_ERROR,
    PARTIALLY_PROCESSED,
    PROCESSED,
    ERROR_ON_SAVE,
    SUCCESS,
    SYS_ERROR,
    SKIPPED
}
