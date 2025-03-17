package com.icicall.lukoil.superproject.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class NotifyTypeConstants {
    public static final String TANKER_UPDATED = "tankerUpdated";
    public static final String TANKER_UPDATED_SUBJECT = "tankerUpdated.subject";
    public static final String TRANSSHIPMENT_ACT_DEVIATION = "transshipmentActDeviation";
    public static final String TRANSSHIPMENT_ACT_DEVIATION_SUBJECT = "transshipmentActDeviation.subject";
    public static final String TRANSSHIPMENT_ACTS_FILE_UPLOAD = "transshipmentActsFileUpload";
    public static final String TRANSSHIPMENT_ACTS_FILE_UPLOAD_SUBJECT = "transshipmentActsFileUpload.subject";
    public static final String PAYMENT_ASSIGNMENT_RECEIVED = "paymentAssignmentReceived";
    public static final String PAYMENT_ASSIGNMENT_RECEIVED_SUBJECT = "paymentAssignmentReceived.subject";
    public static final String ROUTE_TELEGRAM_RECEIVED = "routeTelegramReceived";
    public static final String ROUTE_TELEGRAM_RECEIVED_SUBJECT = "routeTelegramReceived.subject";
    public static final String PAYMENT_ASSIGNMENT_TARIFF_CHANGED = "paymentAssignmentTariffChanged";
    public static final String PAYMENT_ASSIGNMENT_TARIFF_CHANGED_SUBJECT = "paymentAssignmentTariffChanged.subject";
    public static final String ROUTE_TELEGRAM_CORRECTION_RECEIVED = "routeTelegramCorrectionReceived";
    public static final String ROUTE_TELEGRAM_CORRECTION_RECEIVED_SUBJECT = "routeTelegramCorrectionReceived.subject";
    public static final String SHIPPING_DOCUMENT_DATA_REMOVAL = "shippingDocumentDataRemoval";
    public static final String SHIPPING_DOCUMENT_DATA_REMOVAL_SUBJECT = "shippingDocumentDataRemoval.subject";
    public static final String SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED = "shippingDocumentFileUploadFailed";
    public static final String SHIPPING_DOCUMENT_FILE_UPLOAD_FAILED_SUBJECT =
            "shippingDocumentFileUploadFailed.subject";
    public static final String SHIPMENT_DELETED = "shipmentDeleted";
    public static final String SHIPMENT_DELETED_SUBJECT = "shipmentDeleted.subject";
    public static final String ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED =
            "routeTelegramReconciliationFileUploadFailed";
    public static final String ROUTE_TELEGRAM_RECONCILIATION_FILE_UPLOAD_FAILED_SUBJECT =
            "routeTelegramReconciliationFileUploadFailed.subject";
    public static final String ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED =
            "routeTelegramReceiptsFileUploadFailed";
    public static final String ROUTE_TELEGRAM_RECEIPTS_FILE_UPLOAD_FAILED_SUBJECT =
            "routeTelegramReceiptsFileUploadFailed.subject";
    public static final String EMPTY_TANKER_SHIPMENT_CREATION = "emptyTankerShipmentCreation";
    public static final String EMPTY_TANKER_SHIPMENT_CREATION_SUBJECT = "emptyTankerShipmentCreation.subject";
}
