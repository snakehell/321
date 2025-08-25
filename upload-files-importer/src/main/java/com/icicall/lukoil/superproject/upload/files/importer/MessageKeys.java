package com.icicall.lukoil.superproject.upload.files.importer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageKeys {
    public static final String UNKNOWN_OBJECT_CODE = "unknownObjectCode";
    public static final String UNKNOWN_OBJECT = "unknownObject";
    public static final String MISSING_REQUIRED_FIELD = "missingRequiredField";
    public static final String MISSING_EXTERNAL_CODE_MAPPING = "missingExternalCodeMapping";
    public static final String REQUIRED_FIELD = "requiredField";
    public static final String UNPROCESSED_DTO = "unprocessedDto";
    public static final String NO_NOMINATION_FOR_CARGO_INSPECTION = "thereIsNoNominationForCargoInspection";
    public static final String ALREADY_EXISTS_APPROVED_TRANSSHIPMENT_ACT = "alreadyExistsApprovedTransshipmentAct";
    public static final String UPDATE_ALREADY_EXISTED_TRANSSHIPMENT_ACT = "updateAlreadyExistedTransshipmentAct";
    public static final String SHIPMENT_ALREADY_RECEIVED = "shipmentAlreadyReceived";
    public static final String TOO_MANY_TRANSSHIPMENT_ACTS_FOR_CAR = "tooManyTransshipmentActsForCar";
    public static final String OF_RECEIPT = "ofReceipt";
    public static final String OF_DISPATCH = "ofDispatch";
    public static final String DATES_MISMATCHED = "shipmentDateIsAfterActDate";
    public static final String ALREADY_UP_TO_DATE = "alreadyUpToDate";
    public static final String NOT_ENOUGH_VOLUME_BY_CCD = "notEnoughVolumeByCcd";
    public static final String NOT_ENOUGH_ACT_VOLUME = "notEnoughActVolume";
    public static final String SPLIT_SHIPMENTS_IN_DIFFERENT_RECEIPTS = "splitShipmentsInDifferentReceipts";
    public static final String ALREADY_EXISTS_TARIFF = "alreadyExistsTariff";
    public static final String SHIPPING_DOCUMENT_HAS_NOT_REMOVAL_SIGNS = "shippingDocumentHasNotRemovalSigns";
    public static final String SHIPPING_DOCUMENT_NOT_IN_VALID_STATUS = "shippingDocumentNotInValidStatusToUpload";
    public static final String AMOUNT_TO_DISPATCH_IS_BIGGER_THAN_RECEIVED = "amountToDispatchIsBiggerThanReceived";
    public static final String ARRIVAL_DATE_NOT_DETERMINED = "arrivalDateNotDetermined";
    public static final String DUPLICATES_FOUND = "duplicatesFound";
    public static final String FOUND_LEFTOVER = "foundLeftover";
    public static final String PERIOD_CLOSED_FOR_CHANGES = "periodClosedForChanges";
    public static final String RECEIPT_DATE_IS_AFTER_DISPATCH_ACT = "receiptDateIsAfterDispatchAct";
    public static final String THERE_IS_NO_NOMINATION_FOR_TANKER = "thereIsNoNominationForTanker";
    public static final String UNKNOWN_PORT = "unknownPort";
    public static final String UNKNOWN_DESTINATION_POINT = "unknownDestinationPoint";
    public static final String UNKNOWN_VEHICLE_NUMBER = "unknownVehicleNumber";
    public static final String TRANSSHIPMENT_ACTS_UPDATES_DISABLED = "transshipmentActsUpdatesDisabled";
    public static final String INCORRECT_ACT_POSITION_AMOUNT = "incorrectActPositionAmount";
    public static final String RECEIPT_INCORRECT_PROCESSED = "receiptIncorrectProcessed";
    public static final String EMPTY_DESTINATION_POINT = "emptyDestinationPoint";
    public static final String INCORRECT_ACT_DESTINATION_POINT = "incorrectActDestinationPoint";
    public static final String TOO_MANY_DESTINATION_POINTS_FOR_ACT = "tooManyDestinationPointsForAct";
    public static final String ACT_POSITION_CCD_MISMATCHED = "actPositionCcdMismatched";
    public static final String PROCESSED_ROWS_COUNT_BY_CARGO_TYPE = "processedRowsCountByCargoType";
    public static final String SALES_PLACE_DIRECTION_NOT_FOUND = "salesPlaceDirectionNotFound";
}
