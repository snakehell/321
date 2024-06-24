package com.icicall.lukoil.superproject.upload.files.importer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageKeys {
    public static final String UNKNOWN_OBJECT_CODE = "unknownObjectCode";
    public static final String UNKNOWN_OBJECT = "unknownObject";
    public static final String REQUIRED_FIELD = "requiredField";
    public static final String ALREADY_EXISTS = "alreadyExists";
    public static final String FIELDS_MISMATCHED = "fieldsMismatched";
    public static final String UNPROCESSED_DTO = "unprocessedDto";
    public static final String NO_NOMINATION_FOR_CARGO_INSPECTION = "thereIsNoNominationForCargoInspection";
    public static final String ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT = "alreadyExistsApprovedTransshipmentAct";
    public static final String UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT = "updateAlreadyExistedTransshipmentAct";
    public static final String SHIPMENT_ALREADY_RECEIVED = "shipmentAlreadyReceived";
    public static final String TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR = "tooManyTransshipmentActsForCar";
    public static final String TOO_MANY_TRANSSHIPMENT_ACTS = "tooManyTransshipmentActs";
    public static final String OF_RECEIPT = "ofReceipt";
    public static final String OF_DISPATCH = "ofDispatch";
    public static final String MISSING_TRANSSHIPMENT_ACTS = "missingTransshipmentActs";
    public static final String DATES_MISMATCHED = "shipmentDateIsAfterActDate";
    public static final String ALREADY_UP_TO_DATE = "alreadyUpToDate";
    public static final String NOT_ENOUGH_VOLUME_BY_CCD = "notEnoughVolumeByCcd";
    public static final String NOT_ENOUGH_ACT_VOLUME = "notEnoughActVolume";
    public static final String TRANSSHIPMENT_ACTS_DATES_MISMATCHED = "receiptDateIsAfterDispatchDate";
    public static final String SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS = "splitShipmentsInDifferentReceipts";
    public static final String ALREADY_EXISTS_TARIFF = "alreadyExistsTariff";
    public static final String SHIPPING_DOCUMENT_HAS_NOT_REMOVAL_SIGNS = "shippingDocumentHasNotRemovalSigns";
    public static final String SHIPPING_DOCUMENT__NOT_IN_VALID_STATUS = "shippingDocumentNotInValidStatusToUpload";
}
