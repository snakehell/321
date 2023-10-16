package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateTransshipmentActPopup implements Serializable {
    final CargoMovementService cargoMovementService;
    final MaterialTechnicalResourceNodeService materialTechnicalResourceNodeService;
    final TransshipmentActTypeService transshipmentActTypeService;
    final ResourceBundle messagesBundle;

    @Getter
    @Setter
    Operation operation;

    @Getter
    @Setter
    ShipmentConditionDto shipmentCondition;

    @Getter
    @Setter
    CargoType cargoType;

    @Getter
    @Setter
    TransshipmentActTypeDto actType;

    @Getter
    boolean preset;

    @Getter
    boolean shipmentConditionPreset;

    TransshipmentActDto draft;

    public boolean prepare() {
        cargoType = null;
        shipmentCondition = null;
        actType = null;
        operation = null;

        preset = false;
        shipmentConditionPreset = false;
        return true;
    }

    public boolean preparePreset(List<CargoMovementReportDto> selected) {
        StringJoiner messages = validateSelectedActs(selected);

        if (messages.length() > 0) {
            Toasts.showError(messages.toString());
            return false;
        }

        preset = true;

        CargoMovementReportDto reportDto = selected.get(0);

        Operation currentOperation = reportDto.getOperation();
        ActionType currentActionType = extractActionType(reportDto);
        ShipmentConditionDto currentShipmentCondition = null;
        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;

        if (currentActionType == ActionType.DISPATCH) {
            shipmentConditionPreset = true;
            currentShipmentCondition = reportDto.getShipmentCondition();
            transshipmentPoint = reportDto.getDestinationPoint();
            destinationPoint = reportDto.getDestinationPoint();
        }
        if (currentActionType == ActionType.RECEIPT) {
            shipmentConditionPreset = false;
            transshipmentPoint = reportDto.getOperationPoint();
        }

        List<TransshipmentActPositionDto> positions = cargoMovementService.buildPositions(selected);

        draft = TransshipmentActDto.builder()
                .operation(currentOperation.getNextOperation())
                .cargoType(reportDto.getCargoType())
                .material(materialTechnicalResourceNodeService.get(reportDto.getMtrId()))
                .shipmentCondition(currentShipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .positions(positions)
                .build();

        positions.forEach(p -> p.setTransshipmentAct(draft));

        operation = draft.getOperation();
        cargoType = draft.getCargoType();
        shipmentCondition = draft.getShipmentCondition();

        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(resolveActionType(draft.getOperation()))
                .shipmentCondition(draft.getShipmentCondition())
                .build();

        actType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findFirst()
                .orElseThrow();

        return true;
    }

    private ActionType extractActionType(CargoMovementReportDto reportDto) {
        if (reportDto.getDataType() == ReportDataType.SHIPMENT) {
            return ActionType.DISPATCH;
        } else if (reportDto.getDataType() == ReportDataType.TRANSSHIPMENT) {
            return reportDto.getActType().getActionType();
        }
        throw new IllegalArgumentException("Unknown report data type: " + reportDto.getDataType());
    }

    private ActionType resolveActionType(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return ActionType.RECEIPT;
        }
        if (operation == Operation.DISPATCH) {
            return ActionType.DISPATCH;
        }
        return null;
    }

    private StringJoiner validateSelectedActs(Collection<CargoMovementReportDto> selected) {
        StringJoiner messages = new StringJoiner("<br/>");

        if (CollectionUtils.isEmpty(selected)) {
            messages.add(messagesBundle.getString("needToSelectPositionsItemsForTransshipmentActCreation"));
        } else {
            Set<CargoType> cargoTypes = new HashSet<>();
            Set<UUID> mtrIds = new HashSet<>();
            Set<ActionType> actionTypes = new HashSet<>();
            Set<UUID> shipmentConditionIds = new HashSet<>();
            Set<UUID> transshipmentPointIds = new HashSet<>();
            Set<UUID> destinationPointIds = new HashSet<>();

            selected.forEach(i -> {
                cargoTypes.add(i.getCargoType());
                mtrIds.add(i.getMtrId());
                actionTypes.add(extractActionType(i));
                shipmentConditionIds.add(i.getShipmentCondition().getId());
                transshipmentPointIds.add(i.getOperationPoint().getId());

                if (i.getDestinationPoint() != null) {
                    destinationPointIds.add(i.getDestinationPoint().getId());
                }
            });

            if (cargoTypes.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentCargoTypes"));
            }
            if (mtrIds.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentProducts"));
            }

            if (actionTypes.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentOperations"));
            } else {
                ActionType actionType = actionTypes.iterator().next();

                if (actionType == ActionType.DISPATCH) {
                    if (destinationPointIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentDestinationPoints"));
                    }
                    if (shipmentConditionIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentShipmentConditions"));
                    }
                }
                //TODO: check transport hab instead route node
                if (actionType == ActionType.RECEIPT && transshipmentPointIds.size() > 1) {
                    messages.add(messagesBundle.getString("selectedPositionsWithDifferentTransshipmentPoints"));
                }
            }
        }

        return messages;
    }

    public TransshipmentActDto createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createTransshipmentActPopup')).close();");

        if (preset) {
            draft.setActType(actType);
            draft.setShipmentCondition(shipmentCondition);
            return draft;
        } else {
            return TransshipmentActDto.builder()
                    .actType(actType)
                    .operation(operation)
                    .cargoType(cargoType)
                    .shipmentCondition(shipmentCondition)
                    .build();

        }
    }
}
