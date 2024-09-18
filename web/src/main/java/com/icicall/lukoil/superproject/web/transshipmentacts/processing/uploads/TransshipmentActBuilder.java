package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.TransshipmentActData.EntityField;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.isBlank;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_PORT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_VEHICLE_NUMBER;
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

    public TransshipmentActSaved merge(UploadAct uploadAct,
                                       TransshipmentActData transshipmentActData,
                                       List<TransshipmentActData> uploadActPositions) {
        if (transshipmentActData == null) {
            throw new IllegalStateException("Empty uploads");
        }

        TransshipmentActDto entity = uploadAct.create();
        final TransshipmentActSaved actSaved = new TransshipmentActSaved(entity);
        Builder<TransshipmentActDto> status = actSaved.getImportStatusBuilder();

        if (!transshipmentActData.isEnabledFifo() && transshipmentActData.getShipments().isEmpty()) {
            uploadActPositions.forEach(p -> {
                status.addValidationError(Fields.waybillNumber,
                        format(filesImporterMessagesBundle.getString(UNKNOWN_VEHICLE_NUMBER), formMessageDetails(p)));
            });
            uploadAct.failed(transshipmentActData.getDto().getId());
        }

        EntityField<String> actNumber = transshipmentActData.getActNumber(entity.getOperation());
        if (actNumber.isEmpty()) {
            status.addValidationError(actNumber.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setNumber(actNumber.getValue());
        }

        EntityField<LocalDate> actDate = transshipmentActData.getActDate(entity.getOperation());
        if (actDate.isEmpty()) {
            status.addValidationError(actDate.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            LocalDate date = actDate.getValue();
            entity.setDate(date);
            entity.setDeliveryDate(date);
        }

        EntityField<ShipmentConditionDto> actShipmentCondition =
                transshipmentActData.getActShipmentCondition(entity.getOperation());
        if (actShipmentCondition.isEmpty()) {
            status.addValidationError(
                    actShipmentCondition.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setShipmentCondition(actShipmentCondition.getValue());
        }

        fillTransshipmentActType(entity, status);
        fillTanker(entity, transshipmentActData);
        fillVehicleNumber(entity, transshipmentActData);

        final UomDto uom = transshipmentActData.getUom();
        if (uom == null) {
            status.addValidationError(Fields.uomCode, filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        final ShipmentConditionDto shipmentCondition = transshipmentActData.getShipmentCondition();
        if (shipmentCondition == null) {
            status.addValidationError(Fields.shipmentConditionCode,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        EntityField<RouteNodeDto> transshipmentPoint =
                transshipmentActData.getActTransshipmentPoint(entity.getOperation());
        if (transshipmentPoint.isEmpty()) {
            status.addValidationError(
                    transshipmentPoint.getFieldName(), filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        } else {
            entity.setTransshipmentPoint(transshipmentPoint.getValue());
        }

        RouteNodeDto destinationPoint = transshipmentActData.getActDestinationPoint(entity.getOperation());
        if (destinationPoint == null
                && transshipmentActData.getLoadingDestinationPointCode() != null
                && entity.getOperation() == Operation.DISPATCH
                && SEA.equals(entity.getShipmentCondition().getCode())) {

            status.addWarning(Status.Message.Scope.GLOBAL,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_PORT),
                            transshipmentActData.getLoadingDestinationPointCode()));
        }

        entity.setDestinationPoint(destinationPoint);

        return actSaved;
    }

    private String formMessageDetails(TransshipmentActData transshipmentActData) {
        String waybillNumber = extractField(transshipmentActData.getDto(),
                TransshipmentActUploadDto::getWaybillNumber) != null
                ? extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getWaybillNumber)
                : "";
        String shipmentDate = extractField(transshipmentActData.getDto(),
                TransshipmentActUploadDto::getShipmentDate) != null
                ? extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getShipmentDate)
                : "";

        String messageDetails;

        if (isBlank(waybillNumber) && isBlank(shipmentDate)) {
            messageDetails = String.format("№%s",
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getVehicleNumber));
        } else {
            messageDetails = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                    extractField(transshipmentActData.getDto(), TransshipmentActUploadDto::getVehicleNumber),
                    waybillNumber, shipmentDate);
        }

        return messageDetails;
    }

    private void fillTransshipmentActType(TransshipmentActDto entity,
                                          Builder<TransshipmentActDto> status) {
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
            status.addValidationError("transshipmentActType",
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE),
                            String.format("shipmentCondition - %s, action type - %s",
                                    shipmentCondition.getCode(),
                                    actionType.name())));
        }
    }

    private void fillTanker(TransshipmentActDto entity, TransshipmentActData transshipmentActData) {
        if (entity.getOperation() == Operation.DISPATCH
                && entity.getShipmentCondition().getTransportationType() == TransportationType.WATER
                && entity.getDate() != null) {
            Optional.ofNullable(transshipmentActData.getTankerName())
                    .map(t -> TankerSearchCriteria.builder()
                            .name(t)
                            .tankerNameSearchDate(entity.getDate())
                            .searchByActiveName(false)
                            .build())
                    .flatMap(tankerService::findDto)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillVehicleNumber(TransshipmentActDto entity, TransshipmentActData transshipmentActData) {
        if (entity.getOperation() == Operation.DISPATCH
                && entity.getShipmentCondition().getTransportationType() != TransportationType.WATER
                && StringUtils.hasText(transshipmentActData.getLoadingVehicleNumber())) {
            entity.setVehicleNumber(transshipmentActData.getLoadingVehicleNumber());
        }
    }
}
