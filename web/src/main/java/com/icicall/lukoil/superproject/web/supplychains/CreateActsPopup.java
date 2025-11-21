package com.icicall.lukoil.superproject.web.supplychains;

import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.supplychains.SupplyChainsService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionBuildingParameters;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainGroupDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.cargomovement.validation.ActCreationValidationHelper;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;

/**
 * TODO: combine with existing popup in cargo movement.
 */
@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateActsPopup {

    final ShipmentConditions shipmentConditionsKeeper;
    final TransshipmentActTypes transshipmentActTypesKeeper;
    final MaterialTechnicalResourceNodeService materialTechnicalResourceNodeService;
    final ContractService contractService;
    final TankerService tankerService;
    final TransportHubService transportHubService;
    final ShipmentService shipmentService;
    final SupplyChainsService supplyChainsService;
    final RouteNodeService routeNodeService;
    final ActCreationValidationHelper validationHelper;
    final ResourceBundle messagesBundle;

    @Getter
    @Setter
    ShipmentConditionDto shipmentCondition;
    @Getter
    @Setter
    TransshipmentActTypeDto actType;

    @Getter
    CargoType cargoType;
    @Getter
    boolean shipmentConditionPreset;
    @Getter
    List<ShipmentConditionDto> shipmentConditions;
    @Getter
    List<TransshipmentActTypeDto> actTypes;

    List<SupplyChainReportDto> items;
    List<RouteNodeDto> operationPoints;
    RouteNodeDto operationPoint;
    boolean transshipmentFromShipment;
    TransshipmentActDto draft;

    public boolean prepareTransshipment(List<SupplyChainReportDto> selected) {
        operationPoint = null;
        operationPoints = Collections.emptyList();

        items = selected;
        cargoType = CargoType.OIL_PRODUCT;
        ActionType actionType = ActionType.DISPATCH;

        StringJoiner messages = validateSelectedItems(actionType);

        if (messages.length() > 0) {
            ToastAssistant.showError(messages.toString());
            return false;
        }

        actTypes = transshipmentActTypesKeeper.getValuesByActionType(actionType);

        transshipmentFromShipment = false;

        shipmentConditionPreset = false;
        shipmentCondition = null;
        shipmentConditions = Collections.emptyList();
        actType = null;

        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;
        ContractDto salesOrder = null;
        ContractPositionDto salesOrderPosition = null;

        if (!isOnlySurplusesSelected()) {
            SupplyChainReportDto nonSurplusItem = getNonSurplusItems().get(0);

            transshipmentPoint = nonSurplusItem.getOperationPoint();

            salesOrder = nonSurplusItem.getSalesOrderId() != null
                    ? contractService.get(nonSurplusItem.getSalesOrderId())
                    : null;
            salesOrderPosition = nonSurplusItem.getSalesOrderPositionsId() != null
                    ? contractService.getPosition(nonSurplusItem.getSalesOrderPositionsId())
                    : null;

            if (isTransshipmentFromShipment()) {
                shipmentCondition = getNonSurplusItems()
                        .stream()
                        .map(SupplyChainReportDto::getShipmentCondition)
                        .findFirst()
                        .orElseThrow(() -> new NoSuchElementException(
                                "Failed to extract shipment condition value from items collection"));
                shipmentConditions = List.of(shipmentCondition);
                actType = actTypes.stream()
                        .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                        .findFirst()
                        .orElseThrow(() -> new NoSuchElementException(
                                "Act type not found by shipment condition with code: " + shipmentCondition.getCode()));

                transshipmentFromShipment = true;
                destinationPoint = nonSurplusItem.getDestinationPoint();
            }
        }

        MaterialTechnicalResourceNodeDto mtr = materialTechnicalResourceNodeService.get(
                items.get(0).getChainGroup().getMtrId());
        destinationPoint = destinationPoint != null
                ? routeNodeService.get(destinationPoint.getId())
                : null;
        transshipmentPoint = transshipmentPoint != null
                ? routeNodeService.get(transshipmentPoint.getId())
                : null;

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(mtr)
                .salesOrder(salesOrder)
                .salesOrderPosition(salesOrderPosition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .transshipmentFromShipment(transshipmentFromShipment)
                .build();

        return true;
    }

    public boolean prepareReceiptTransshipment(List<SupplyChainReportDto> selected) {
        operationPoint = null;
        operationPoints = Collections.emptyList();

        items = selected;
        cargoType = CargoType.OIL_PRODUCT;
        ActionType actionType = ActionType.RECEIPT;
        transshipmentFromShipment = false;

        StringJoiner messages = validateSelectedItems(actionType);

        if (messages.length() > 0) {
            ToastAssistant.showError(messages.toString());
            return false;
        }

        actTypes = transshipmentActTypesKeeper.getValuesByActionType(actionType);

        shipmentConditionPreset = true;
        shipmentCondition = items.stream()
                .map(SupplyChainReportDto::getShipmentCondition)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "Failed to extract shipment condition value from items collection"));
        shipmentConditions = List.of(shipmentCondition);
        actType = actTypes.stream()
                .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Act type not found by shipment condition with code: "
                        + shipmentCondition.getCode()));

        SupplyChainReportDto item = items.get(0);
        TankerDto tanker = null;
        if (shipmentCondition.getTransportationType() == TransportationType.WATER && hasOnlyOneTanker()) {
            tanker = tankerService.get(item.getTankerId());
        }

        MaterialTechnicalResourceNodeDto mtr = materialTechnicalResourceNodeService.get(
                item.getChainGroup().getMtrId());
        ContractDto salesOrder = item.getSalesOrderId() != null
                ? contractService.get(item.getSalesOrderId())
                : null;
        ContractPositionDto salesOrderPosition = item.getSalesOrderPositionsId() != null
                ? contractService.getPosition(item.getSalesOrderPositionsId())
                : null;
        RouteNodeDto transshipmentPoint = item.getDestinationPoint() != null
                ? routeNodeService.get(item.getDestinationPoint().getId())
                : null;
        RouteNodeDto destinationPoint = item.getDestinationPoint() != null
                ? routeNodeService.get(item.getDestinationPoint().getId())
                : null;

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(mtr)
                .salesOrder(salesOrder)
                .salesOrderPosition(salesOrderPosition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .tanker(tanker)
                .build();

        return true;
    }

    private StringJoiner validateSelectedItems(ActionType actionType) {
        StringJoiner messages = new StringJoiner(LINE_BREAK);

        if (CollectionUtils.isEmpty(items)) {
            messages.add(messagesBundle.getString("needToSelectPositionsItemsForTransshipmentActCreation"));
        } else if (isShortagesPresent()) {
            messages.add(messagesBundle.getString("notPossibleToFormTransshipmentActBasedOnShortage"));
        } else {
            Set<UUID> mtrIds = new HashSet<>();
            Set<UUID> shipmentConditionIds = new HashSet<>();
            Set<UUID> salesOrderIds = new HashSet<>();
            Set<UUID> salesOrderPositionIds = new HashSet<>();
            Set<UUID> transshipmentPointIds = new HashSet<>();
            Set<UUID> destinationPointIds = new HashSet<>();

            getNonSurplusItems()
                    .forEach(i -> {
                        shipmentConditionIds.add(i.getShipmentCondition().getId());
                        salesOrderIds.add(i.getSalesOrderId());
                        salesOrderPositionIds.add(i.getSalesOrderPositionsId());
                        if (i.getDestinationPoint() != null) {
                            destinationPointIds.add(i.getDestinationPoint().getId());
                        }
                    });

            items.forEach(i -> {
                mtrIds.add(i.getChainGroup().getMtrId());
                transshipmentPointIds.add(i.getOperationPoint().getId());
            });

            switch (actionType) {
                case RECEIPT -> {
                    if (!isValidSelectionForReceipt()) {
                        messages.add(messagesBundle.getString("needToChooseRefineryShipmentsOrDispatchActs"));
                    }
                }
                case DISPATCH -> {
                    if (!isValidSelectionForDispatch()) {
                        messages.add(messagesBundle.getString(
                                "selectedRecordsOtherThanInventorySurplusesMustHaveSameOperation"));
                    }
                }
                default -> throw new IllegalStateException("Unexpected action type: " + actionType);
            }

            if (hasPositionsWithIncorrectType(actionType)) {
                String messageKey = actionType == ActionType.DISPATCH
                        ? "notPossibleToFormDispatchDocumentBasedOnDispatchActs"
                        : "notPossibleToFormReceiptDocumentBasedOnReceiptActs";
                messages.add(messagesBundle.getString(messageKey));
            }

            Set<UUID> surplusIds = getSurplusItems()
                    .stream()
                    .map(SupplyChainReportDto::getChainGroup)
                    .map(ChainGroupDto::getId)
                    .collect(Collectors.toSet());

            if (!CollectionUtils.isEmpty(surplusIds)) {
                String deletedSurplusesValidationResult = validationHelper.validateDeletedSurpluses(surplusIds);
                if (!StringUtils.isBlank(deletedSurplusesValidationResult)) {
                    messages.add(format(messagesBundle.getString("unableToCreateDocumentBasedOnDeletedSurpluses"),
                            deletedSurplusesValidationResult));
                }
            }

            List<SupplyChainReportDto> shippedDocuments = getShippedDocuments();
            if (!CollectionUtils.isEmpty(shippedDocuments)) {
                StringJoiner joiner = new StringJoiner(", ");
                joiner.add(format(messagesBundle.getString("transshipmentActWasCompletelyShipped"),
                        getFormattedShippedDocuments(shippedDocuments)));

                if (shippedDocuments.size() == items.size()) {
                    messages.add(joiner.toString());
                } else {
                    items.removeIf(getShippedPredicate());

                    joiner.add(messagesBundle.getString("positionsHaveNotBeenAdded"));
                    ToastAssistant.showInfo(joiner.toString());
                }
            }

            if (isShipmentsOrSurplusesSelected()) {
                Set<UUID> shipmentIds = getNonSurplusItems()
                        .stream()
                        .map(SupplyChainReportDto::getChainGroup)
                        .map(ChainGroupDto::getId)
                        .collect(Collectors.toSet());

                if (!CollectionUtils.isEmpty(shipmentIds)) {
                    String receivedShipmentsValidationResult = validationHelper.validateReceivedShipments(shipmentIds);
                    if (!StringUtils.isBlank(receivedShipmentsValidationResult)) {
                        messages.add(format(messagesBundle.getString("shipmentsWereAlreadyReceived"),
                                receivedShipmentsValidationResult));
                    }

                    boolean oppositeActsExist = shipmentService.oppositeActPositionsExist(
                            shipmentIds, actionType == ActionType.DISPATCH);
                    if (oppositeActsExist) {
                        messages.add(messagesBundle.getString("selectedPositionsHaveOppositeNextActsThanCreated"));
                    }

                    String deletedShipmentsValidationResult = validationHelper.validateDeletedShipments(shipmentIds);
                    if (!StringUtils.isBlank(deletedShipmentsValidationResult)) {
                        messages.add(format(messagesBundle.getString("unableToCreateDocumentBasedOnDeletedShipments"),
                                deletedShipmentsValidationResult));
                    }
                }
            } else {
                Set<UUID> actIds = getNonSurplusItems()
                        .stream()
                        .map(SupplyChainReportDto::getActId)
                        .collect(Collectors.toSet());

                if (!CollectionUtils.isEmpty(actIds)) {
                    String actsWithDeletedShipmentsValidationResult =
                            validationHelper.validateActsWithDeletedShipments(actIds);
                    if (!StringUtils.isBlank(actsWithDeletedShipmentsValidationResult)) {
                        messages.add(format(messagesBundle.getString("unableToCreateDocumentWithDeletedShipments"),
                                actsWithDeletedShipmentsValidationResult));
                    }
                }
            }

            if (salesOrderIds.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentSalesOrder"));
            }

            if (salesOrderPositionIds.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentSalesOrderPositions"));
            }

            if (mtrIds.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentProducts"));
            }

            if (!isOnlySurplusesSelected()) {
                boolean basedOnDispatch = getNonSurplusItems()
                        .stream()
                        .allMatch(i -> i.isShipment()
                                || (i.isActPosition() && i.getActType().getActionType() == ActionType.DISPATCH));

                if (basedOnDispatch) {
                    if (destinationPointIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentDestinationPoints"));
                    }

                    if (shipmentConditionIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentShipmentConditions"));
                    } else {
                        getNonSurplusItems()
                                .stream()
                                .findFirst()
                                .map(SupplyChainReportDto::getShipmentCondition)
                                .map(ShipmentConditionDto::getTransportationType)
                                .filter(t -> t == TransportationType.WATER)
                                .ifPresent(t -> {
                                    boolean selectedPositionsWithEmptyTanker = getNonSurplusItems().stream()
                                            .anyMatch(s -> s.getTankerId() == null);

                                    if (selectedPositionsWithEmptyTanker) {
                                        messages.add(messagesBundle.getString("selectedPositionsWithEmptyTanker"));
                                    }
                                });
                    }
                }
            }

            boolean basedOnSurplusAndReceiptActs = isAllMatching(s -> s.isSurplus()
                    || (s.isActPosition() && s.getActType().getActionType() == ActionType.RECEIPT));

            if (basedOnSurplusAndReceiptActs && transshipmentPointIds.size() > 1) {
                Set<TransportationRouteNodeData> transportHubs =
                        transportHubService.findTransportRouteNodes(transshipmentPointIds);
                if (transportHubs.size() > 1) {
                    messages.add(
                            messagesBundle.getString("selectedPositionsWithDifferentTransportHubsOrPoints"));
                }
            }
        }

        return messages;
    }

    private boolean isShortagesPresent() {
        return items.stream()
                .anyMatch(SupplyChainReportDto::isShortage);
    }

    private boolean isShipmentsOrSurplusesSelected() {
        return isAllMatching(i -> i.isSurplus() || i.isShipment());
    }

    private boolean isActsOrSurplusesSelected() {
        return isAllMatching(i -> i.isSurplus() || i.isActPosition());
    }

    private boolean isOnlyShipmentsSelected() {
        return isAllMatching(SupplyChainReportDto::isShipment);
    }

    private boolean isOnlyActsSelected() {
        return isAllMatching(SupplyChainReportDto::isActPosition);
    }

    private boolean isOnlySurplusesSelected() {
        return isAllMatching(SupplyChainReportDto::isSurplus);
    }

    private boolean isAllMatching(Predicate<SupplyChainReportDto> predicate) {
        return items.stream()
                .allMatch(predicate);
    }

    private boolean isValidSelectionForReceipt() {
        return isOnlyShipmentsSelected() || isOnlyActsSelected();
    }

    private boolean isValidSelectionForDispatch() {
        return isShipmentsOrSurplusesSelected() || isActsOrSurplusesSelected();
    }

    private List<SupplyChainReportDto> getShippedDocuments() {
        return items.stream()
                .filter(getShippedPredicate())
                .collect(Collectors.toList());
    }

    private Predicate<SupplyChainReportDto> getShippedPredicate() {
        return i -> i.getRemains() != null && i.getRemains().signum() <= 0;
    }

    private String getFormattedShippedDocuments(List<SupplyChainReportDto> shippedDocuments) {
        return shippedDocuments.stream()
                .map(SupplyChainReportDto::getDocumentNumber)
                .collect(Collectors.joining(", "));
    }

    private boolean isTransshipmentFromShipment() {
        return getNonSurplusItems()
                .stream()
                .allMatch(SupplyChainReportDto::isShipment);
    }

    private boolean hasOnlyOneTanker() {
        return items.stream()
                .map(SupplyChainReportDto::getTankerId)
                .filter(Objects::nonNull)
                .distinct()
                .count() == 1;
    }

    private boolean hasPositionsWithIncorrectType(ActionType actionType) {
        return items.stream()
                .filter(SupplyChainReportDto::isActPosition)
                .map(SupplyChainReportDto::getActType)
                .map(TransshipmentActTypeDto::getActionType)
                .anyMatch(actionType::equals);
    }

    private List<SupplyChainReportDto> getSurplusItems() {
        return items.stream()
                .filter(SupplyChainReportDto::isSurplus)
                .collect(Collectors.toList());
    }

    private List<SupplyChainReportDto> getNonSurplusItems() {
        return items.stream()
                .filter(i -> !i.isSurplus())
                .collect(Collectors.toList());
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
            setOperationPointValues();
        } else {
            shipmentCondition = null;
        }
    }

    private void setOperationPointValues() {
        SupplyChainReportDto reportDto = items.get(0);
        RouteNodeDto operationPoint = routeNodeService.get(reportDto.getOperationPoint().getId());

        operationPoints = transportHubService.findTransshipmentUnitsFor(operationPoint,
                shipmentCondition.getCode(),
                cargoType);

        if (operationPoints.size() == 1) {
            this.operationPoint = operationPoints.get(0);
        } else if (operationPoints.isEmpty()) {
            operationPoints = List.of(operationPoint);
            this.operationPoint = operationPoints.get(0);
        }
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createActsPopup')).close();");

        draft.setActType(actType);
        draft.setShipmentCondition(shipmentCondition);

        if (actType.getActionType().equals(ActionType.DISPATCH) && operationPoint != null) {
            draft.setTransshipmentPoint(operationPoint);
        }

        TransshipmentActPositionBuildingParameters parameters = TransshipmentActPositionBuildingParameters.builder()
                .items(items)
                .shipmentCondition(shipmentCondition)
                .actType(actType)
                .build();

        var positions = supplyChainsService.buildPositions(parameters);
        positions.forEach(p -> p.setTransshipmentAct(draft));
        draft.setPositions(positions);

        return EditableData.of(draft);
    }
}
