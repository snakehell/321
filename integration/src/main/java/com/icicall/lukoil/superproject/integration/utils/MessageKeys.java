package com.icicall.lukoil.superproject.integration.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageKeys {
    public static final String UNKNOWN_OBJECT_CODE = "unknownObjectCode";
    public static final String REQUIRED_FIELD = "requiredField";
    public static final String FIELDS_MISMATCHED = "fieldsMismatched";
    public static final String EXPORT_DATA_ERROR = "exportDataError";
    public static final String INTEGRATION_REQUEST_SENT = "integrationRequestSent";
    public static final String INTEGRATION_REQUEST_FAILED_TRANSFER = "integrationRequestFailedTransfer";
    public static final String INTEGRATION_REQUEST_SKIPPED_TRANSFER = "integrationRequestSkippedTransfer";
    public static final String INTEGRATION_REQUEST_UNKNOWN_TRANSFER_STATUS = "integrationRequestUnknownTransferStatus";
}
