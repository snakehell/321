package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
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
import java.util.Collections;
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
    final ResourceBundle messagesBundle;
    final ShipmentConditions shipmentConditionsKeeper;
    final TransshipmentActTypes transshipmentActTypesKeeper;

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

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @Getter
    List<TransshipmentActTypeDto> actTypes;

    TransshipmentActDto draft;

    public boolean prepare() {
        actTypes = transshipmentActTypesKeeper.getValues();
        cargoType = null;
        shipmentCondition = null;
        actType = null;

        preset = false;
        shipmentConditionPreset = false;
        shipmentConditions = Collections.emptyList();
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

        ActionType currentActionType = extractActionType(reportDto);
        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;

        ActionType actionType = resolveActionType(reportDto.getOperation().getNextOperation());
        actTypes = transshipmentActTypesKeeper.getValuesByActionType(actionType);

        if (currentActionType == ActionType.DISPATCH) {
            transshipmentPoint = reportDto.getDestinationPoint();
            destinationPoint = reportDto.getDestinationPoint();

            shipmentConditionPreset = true;
            shipmentCondition = reportDto.getShipmentCondition();
            shipmentConditions = List.of(shipmentCondition);

            actType = actTypes.stream()
                    .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                    .findFirst()
                    .orElseThrow();
        }

        if (currentActionType == ActionType.RECEIPT) {
            transshipmentPoint = reportDto.getOperationPoint();

            shipmentConditionPreset = false;
            shipmentCondition = null;
            shipmentConditions = Collections.emptyList();
            actType = null;
        }

        cargoType = reportDto.getCargoType();
        List<TransshipmentActPositionDto> positions = cargoMovementService.buildPositions(selected);

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(materialTechnicalResourceNodeService.get(reportDto.getMtrId()))
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .positions(positions)
                .build();

        positions.forEach(p -> p.setTransshipmentAct(draft));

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

                if (actionType == ActionType.COMMISSION_ACCEPTANCE) {
                    messages.add(messagesBundle.getString("unableToCreateTransshipmentActForSelectedPosition"));
                }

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

    public void onActTypeChange() {
        if (shipmentConditionPreset) {
            return;
        }

        if (actType == null) {
            shipmentConditions = Collections.emptyList();
            return;
        }

        shipmentConditions = shipmentConditionsKeeper.getValuesByTransshipmentActType(actType);

        if (!CollectionUtils.isEmpty(shipmentConditions) && shipmentConditions.size() == 1) {
            shipmentCondition = shipmentConditions.get(0);
        } else {
            shipmentCondition = null;
        }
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
                    .cargoType(cargoType)
                    .shipmentCondition(shipmentCondition)
                    .build();

        }
    }
}
