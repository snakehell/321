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
    public static final String MISSING_PAYMENT_ASSIGNMENT = "missingPaymentAssignment";
    public static final String MISSING_PAYMENT_ASSIGNMENT_DATE = "missingPaymentAssignmentDate";
    public static final String MISSING_PAYMENT_ASSIGNMENT_NUMBER = "missingPaymentAssignmentNumber";
    public static final String INCORRECT_PLAN_BATCH_NUMBER_FORMAT = "incorrectPlanBatchNumberFormat";
    public static final String MISSING_PLAN_BATCH = "missingPlanBatch";
    public static final String PAYMENT_ASSIGNMENT_DELETED = "paymentAssignmentDeleted";
    public static final String PLAN_BATCH_DELETED = "planBatchDeleted";
    public static final String END_DATE_IS_BEFORE_START_DATE_IN_COUNTERPARTY_HISTORY =
            "endDateIsBeforeStartDateInCounterpartyHistory";
    public static final String PERIODS_IN_DIFFERENT_HISTORIES_HAVE_INTERSECTIONS_OR_TIME_INTERVALS_BETWEEN_THEM =
            "periodsInDifferentHistoriesHaveIntersectionsOrTimeIntervalsBetweenThem";
}
