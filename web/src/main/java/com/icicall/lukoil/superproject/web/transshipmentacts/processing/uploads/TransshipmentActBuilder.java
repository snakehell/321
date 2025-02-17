package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.INCORRECT_ACT_DESTINATION_POINT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_DESTINATION_POINT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.TOO_MANY_DESTINATION_POINTS_FOR_ACT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_DESTINATION_POINT;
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
        entity.setNumber(uploadAct.getNumber());
        entity.setDate(uploadAct.getDate());
        entity.setAmount(buildAmount(uploadAct.getTonUom()));

        return new TransshipmentActSaved(entity);
    }

    public TransshipmentActSaved buildFull(UploadAct uploadAct,
                                           UploadActsDestinationPointValidator destinationPointValidator) {
        TransshipmentActDto entity = uploadAct.create();
        final TransshipmentActSaved actSaved = new TransshipmentActSaved(entity);
        final UploadResult.Builder<TransshipmentActDto> status = actSaved.getImportStatusBuilder();

        entity.setNumber(uploadAct.getNumber());
        entity.setDate(uploadAct.getDate());
        entity.setDeliveryDate(uploadAct.getDate());
        entity.setShipmentCondition(uploadAct.getShipmentCondition());
        entity.setAmount(buildAmount(uploadAct.getTonUom()));

        fillTransshipmentActType(entity, status);

        if (uploadAct.getOperation() == Operation.DISPATCH) {
            RouteNodeDto destinationPoint = uploadAct.getDestinationPoint();

            if (destinationPoint == null
                    && uploadAct.getDestinationPointCode() != null) {
                String pattern;
                if (SEA.equals(entity.getShipmentCondition().getCode())) {
                    pattern = filesImporterMessagesBundle.getString(UNKNOWN_PORT);
                } else {
                    pattern = filesImporterMessagesBundle.getString(UNKNOWN_DESTINATION_POINT);
                }

                status.addWarning(format(pattern, uploadAct.getDestinationPointCode()));
            }

            entity.setDestinationPoint(destinationPoint);

            fillTanker(entity, uploadAct);
            fillVehicleNumber(entity, uploadAct);
        }

        if (destinationPointValidator.isRequiredDestinationPointMissing(uploadAct)) {
            status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                    filesImporterMessagesBundle.getString(REQUIRED_DESTINATION_POINT));
        }

        if (destinationPointValidator.isMultipleDestinationPoints(uploadAct, true)) {
            val messageDetails = format(filesImporterMessagesBundle.getString("formattedShipmentData"),
                    uploadAct.getVehicleNumber(),
                    uploadAct.getNumber(),
                    DateUtils.getDateFormatter().format(uploadAct.getDate()));

            status.addError(UploadResult.Category.ENTITY_MISMATCH_STATE,
                    format(filesImporterMessagesBundle.getString(INCORRECT_ACT_DESTINATION_POINT), messageDetails));
        }

        if (destinationPointValidator.isMultipleDestinationPoints(uploadAct, false)) {
            status.addWarning(format(filesImporterMessagesBundle.getString(TOO_MANY_DESTINATION_POINTS_FOR_ACT),
                    uploadAct.getNumber(),
                    DateUtils.getDateFormatter().format(uploadAct.getDate())));
        }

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

    private void fillTanker(TransshipmentActDto entity, UploadAct uploadAct) {
        if (entity.getShipmentCondition().getTransportationType() == TransportationType.WATER
                && entity.getDate() != null) {
            Optional.ofNullable(uploadAct.getVehicleNumber())
                    .map(t -> TankerSearchCriteria.builder()
                            .name(t)
                            .tankerNameSearchDate(entity.getDate())
                            .searchByActiveName(false)
                            .build())
                    .flatMap(tankerService::findDto)
                    .ifPresent(entity::setTanker);
        }
    }

    private void fillVehicleNumber(TransshipmentActDto entity, UploadAct uploadAct) {
        if (entity.getShipmentCondition().getTransportationType() != TransportationType.WATER
                && StringUtils.hasText(uploadAct.getVehicleNumber())) {
            entity.setVehicleNumber(uploadAct.getVehicleNumber());
        }
    }

    protected AmountDto buildAmount(UomDto uom) {
        return AmountDto.builder()
                .value(BigDecimal.ZERO)
                .uom(uom)
                .build();
    }
}
