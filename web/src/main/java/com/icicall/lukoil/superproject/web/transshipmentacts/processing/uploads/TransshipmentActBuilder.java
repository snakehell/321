package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.ConvertedData.EntityField;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_PORT;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class TransshipmentActBuilder {
    //TODO: move to web
    ResourceBundle filesImporterMessagesBundle;
    TankerService tankerService;
    TransshipmentActTypeService transshipmentActTypeService;

    public TransshipmentActSaved build(UploadAct uploadAct) {
        TransshipmentActDto entity = uploadAct.create();
        entity.setId(UUID.randomUUID());
        entity.setNumber(uploadAct.getNumber());
        entity.setDate(uploadAct.getDate());

        return new TransshipmentActSaved(entity);
    }

    public TransshipmentActSaved build(UploadAct uploadAct,
                                       ConvertedData convertedData) {
        if (convertedData == null) {
            throw new IllegalStateException("Empty uploads");
        }

        TransshipmentActDto entity = uploadAct.create();
        final TransshipmentActSaved actSaved = new TransshipmentActSaved(entity);
        UploadResult.Builder<TransshipmentActDto> status = actSaved.getImportStatusBuilder();

        EntityField<String> actNumber = convertedData.getActNumber(entity.getOperation());
        if (actNumber.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    actNumber.getFieldName(),
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setNumber(actNumber.getValue());
        }

        EntityField<LocalDate> actDate = convertedData.getActDate(entity.getOperation());
        if (actDate.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    actDate.getFieldName(),
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            LocalDate date = actDate.getValue();
            entity.setDate(date);
            entity.setDeliveryDate(date);
        }

        EntityField<ShipmentConditionDto> actShipmentCondition =
                convertedData.getActShipmentCondition(entity.getOperation());
        if (actShipmentCondition.isEmpty()) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    actShipmentCondition.getFieldName(),
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setShipmentCondition(actShipmentCondition.getValue());
        }

        fillTransshipmentActType(entity, status);
        fillTanker(entity, convertedData);
        fillVehicleNumber(entity, convertedData);

        final UomDto uom = convertedData.getUom();
        if (uom == null) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.uomCode,
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        final ShipmentConditionDto shipmentCondition = convertedData.getShipmentCondition();
        if (shipmentCondition == null) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    Fields.shipmentConditionCode,
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        EntityField<RouteNodeDto> transshipmentPoint =
                convertedData.getActTransshipmentPoint(entity.getOperation());
        if (transshipmentPoint.isEmpty() && entity.getOperation() == Operation.RECEIPT) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    transshipmentPoint.getFieldName(),
                    null,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setTransshipmentPoint(transshipmentPoint.getValue());
        }

        RouteNodeDto destinationPoint = convertedData.getActDestinationPoint(entity.getOperation());
        if (destinationPoint == null
                && convertedData.getLoadingDestinationPointCode() != null
                && entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {

            status.addWarning(format(filesImporterMessagesBundle.getString(UNKNOWN_PORT),
                    convertedData.getLoadingDestinationPointCode()));
        }

        entity.setDestinationPoint(destinationPoint);

        return actSaved;
    }

    private void fillTransshipmentActType(TransshipmentActDto entity,
                                          UploadResult.Builder<TransshipmentActDto> status) {
        if (entity.getShipmentCondition() == null) {
            return;
        }

        ShipmentConditionDto shipmentCondition = entity.getShipmentCondition();

        val shipmentConditionFilter = ShipmentConditionDto.builder()
                .id(shipmentCondition.getId())
                .code(shipmentCondition.getCode())
                .build();

        ActionType actionType = entity.getOperation() == Operation.RECEIPT
                ? ActionType.RECEIPT
                : ActionType.DISPATCH;

        val searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(actionType)
                .shipmentCondition(shipmentConditionFilter)
                .outside(false)
                .build();

        val foundTransshipmentActType = transshipmentActTypeService.find(searchCriteria);
        if (foundTransshipmentActType.isPresent()) {
            entity.setActType(foundTransshipmentActType.get());
        } else {
            status.addError(UploadResult.Category.MISSING_ENTITY,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            String.format("shipmentCondition - %s, action type - %s",
                                    shipmentCondition.getCode(),
                                    actionType.name())));
        }
    }

    private void fillTanker(TransshipmentActDto entity, ConvertedData convertedData) {
        if (entity.getOperation() == Operation.DISPATCH
                && entity.getShipmentCondition().getTransportationType() == TransportationType.WATER
                && entity.getDate() != null) {
            Optional.ofNullable(convertedData.getTankerName())
                    .map(t -> TankerSearchCriteria.builder()
                            .name(t)
                            .tankerNameSearchDate(entity.getDate())
                            .searchByActiveName(false)
                            .build())
                    .flatMap(tankerService::findDto)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillVehicleNumber(TransshipmentActDto entity, ConvertedData convertedData) {
        if (entity.getOperation() == Operation.DISPATCH
                && entity.getShipmentCondition().getTransportationType() != TransportationType.WATER
                && StringUtils.hasText(convertedData.getLoadingVehicleNumber())) {
            entity.setVehicleNumber(convertedData.getLoadingVehicleNumber());
        }
    }
}
