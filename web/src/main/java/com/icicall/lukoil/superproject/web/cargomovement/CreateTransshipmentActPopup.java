package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.CustomCargoDeclarationRow;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS;
import static java.text.MessageFormat.format;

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
    final TankerloadService tankerloadService;
    final TransportHubService transportHubService;
    final TankerService tankerService;
    final ContractService contractService;
    final ShipmentService shipmentService;
    final TransshipmentActService transshipmentActService;

    @Getter
    @Setter
    boolean selectedByFifo;

    @Getter
    @Setter
    BigDecimal totalMass;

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
    @Setter
    LocalDate date;

    @Getter
    @Setter
    TankerloadPositionDto tankerLoadPosition;

    @Getter
    @Setter
    MaterialTechnicalResourceNodeDto mtr;

    @Getter
    @Setter
    List<RouteNodeDto> operationPoints;

    @Getter
    @Setter
    RouteNodeDto operationPoint;

    @Getter
    boolean preset;

    @Getter
    boolean shipmentConditionPreset;

    @Getter
    boolean transshipmentFromShipment;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @Getter
    List<TransshipmentActTypeDto> actTypes;

    @Getter
    List<TankerloadPositionDto> availableTankerloadPositions = new ArrayList<>();

    @Getter
    @Setter
    List<CargoMovementReportDto> selectedItems;

    @Getter
    final List<CustomCargoDeclarationRow> ccdRows = new ArrayList<>();

    TransshipmentActDto draft;

    public boolean prepare() {
        actTypes = transshipmentActTypesKeeper.getValues();
        cargoType = null;
        shipmentCondition = null;
        actType = null;
        date = null;
        tankerLoadPosition = null;
        mtr = null;
        operationPoint = null;
        operationPoints = Collections.emptyList();
        selectedItems = Collections.emptyList();
        availableTankerloadPositions.clear();

        preset = false;
        selectedByFifo = false;
        totalMass = null;
        shipmentConditionPreset = false;
        shipmentConditions = Collections.emptyList();
        transshipmentFromShipment = false;
        ccdRows.clear();
        return true;
    }

    public boolean preparePreset(List<CargoMovementReportDto> selected) {
        transshipmentFromShipment = false;
        selectedItems = selected;
        StringJoiner messages = validateSelectedActs(selectedItems);

        if (messages.length() > 0) {
            Toasts.showError(messages.toString());
            return false;
        }

        preset = true;
        selectedByFifo = false;
        totalMass = null;
        ccdRows.clear();

        CargoMovementReportDto reportDto = selectedItems.get(0);

        ActionType currentActionType = extractActionType(reportDto);
        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;
        TankerDto tanker = null;

        ActionType actionType = resolveActionType(currentActionType);
        actTypes = transshipmentActTypesKeeper.getValuesByActionType(actionType);

        if (currentActionType == ActionType.DISPATCH) {
            transshipmentPoint = reportDto.getDestinationPoint();
            destinationPoint = reportDto.getDestinationPoint();

            shipmentConditionPreset = true;
            shipmentCondition = reportDto.getShipmentCondition();
            shipmentConditions = List.of(shipmentCondition);

            if (shipmentCondition.getTransportationType() == TransportationType.WATER
                    && hasUniqueFields(selected, CargoMovementReportDto::getTankerId)) {

                tanker = tankerService.get(reportDto.getTankerId());
            }

            actType = actTypes.stream()
                    .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                    .findFirst()
                    .orElseThrow();
        }

        if (currentActionType == ActionType.RECEIPT) {
            fillCustomsCargoDeclarationRows();
            transshipmentPoint = reportDto.getOperationPoint();

            shipmentConditionPreset = false;
            shipmentCondition = null;
            shipmentConditions = Collections.emptyList();
            actType = null;
        }

        cargoType = reportDto.getCargoType();
        mtr = materialTechnicalResourceNodeService.get(reportDto.getMtrId());
        ContractDto salesOrder = reportDto.getSalesOrder() != null && reportDto.getSalesOrder().getId() != null
                ? contractService.get(reportDto.getSalesOrder().getId())
                : null;
        ContractPositionDto salesOrderPosition = reportDto.getSalesOrderPositionsId() != null
                ? contractService.getPosition(reportDto.getSalesOrderPositionsId())
                : null;

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(mtr)
                .salesOrder(salesOrder)
                .salesOrderPosition(salesOrderPosition)
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .tanker(tanker)
                .build();

        return true;
    }

    public boolean prepareTransshipmentFromShipmentPreset(List<CargoMovementReportDto> selected) {
        transshipmentFromShipment = true;
        selectedItems = selected;

        StringJoiner messages = validateSelectedActs(selectedItems);

        if (messages.length() > 0) {
            Toasts.showError(messages.toString());
            return false;
        }

        preset = true;
        selectedByFifo = false;
        totalMass = null;
        operationPoint = null;

        CargoMovementReportDto reportDto = selectedItems.get(0);

        actTypes = transshipmentActTypesKeeper.getValuesByActionType(ActionType.DISPATCH);

        shipmentConditionPreset = false;
        shipmentCondition = reportDto.getShipmentCondition();
        shipmentConditions = List.of(shipmentCondition);

        actType = actTypes.stream()
                .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                .findFirst()
                .orElseThrow();

        cargoType = reportDto.getCargoType();
        mtr = materialTechnicalResourceNodeService.get(reportDto.getMtrId());

        RouteNodeDto transshipmentPoint = reportDto.getShipmentPoint();
        RouteNodeDto destinationPoint = reportDto.getDestinationPoint();

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(mtr)
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .transshipmentFromShipment(true)
                .build();

        return true;
    }

    private void fillCustomsCargoDeclarationRows() {
        var actIds = selectedItems.stream()
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toSet());

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(actIds)
                .build();

        // Получение неудаленных позиций выбранных актов с проставлением нынешнего акта
        // в роли "предыдущего" плеча для группировки при расчете остатков.
        var preprocessedPositions = transshipmentActService.getActs(searchCriteria)
                .stream()
                .flatMap(a -> a.getPositions().stream())
                .filter(p -> !p.isDeleted())
                .peek(p -> p.setPreviousTransshipmentAct(p.getTransshipmentAct()))
                .collect(Collectors.toList());

        preprocessedPositions = cargoMovementService.calculatePositionsVolumes(actIds, preprocessedPositions);

        ccdRows.addAll(preprocessedPositions.stream()
                .sorted(TransshipmentActPositionComparatorProvider.getPositionComparator())
                .collect(Collectors.groupingBy(
                        p -> Optional.ofNullable(p.getCustomsCargoDeclaration()),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .entrySet()
                .stream()
                .map(CustomCargoDeclarationRow::new)
                .collect(Collectors.toList()));;
    }

    private <T> boolean hasUniqueFields(Collection<CargoMovementReportDto> selected,
                                        Function<CargoMovementReportDto, T> mapper) {
        return selected.stream()
                .map(mapper)
                .distinct()
                .count() == 1;
    }

    private void setOperationPointValues(CargoMovementReportDto reportDto) {
        operationPoints = transportHubService.findTransshipmentUnitsFor(reportDto.getOperationPoint(),
                shipmentCondition.getCode(),
                reportDto.getCargoType());

        if (operationPoints.size() == 1) {
            operationPoint = operationPoints.get(0);
        } else if (operationPoints.size() == 0) {
            operationPoints = List.of(reportDto.getOperationPoint());
            operationPoint = operationPoints.get(0);
        }

        if (KsssCodeConstants.ShipmentCondition.SEA.equals(shipmentCondition.getCode())) {
            updateTankerloadPositions();
        }
    }

    private void updateTankerloadPositions() {
        availableTankerloadPositions.clear();

        if (cargoType != null && date != null && mtr != null && operationPoint != null) {
            TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                    .cargoType(cargoType)
                    .transshipmentPoint(operationPoint)
                    .material(mtr)
                    .dateSince(date.minusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS))
                    .dateTill(date.plusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS))
                    .draft(false)
                    .build();

            availableTankerloadPositions.addAll(tankerloadService.getAllTankerloadPositions(searchCriteria));
        }
    }

    private ActionType extractActionType(CargoMovementReportDto reportDto) {
        if (reportDto.getDataType() == ReportDataType.SHIPMENT) {
            return ActionType.DISPATCH;
        } else if (reportDto.getDataType() == ReportDataType.TRANSSHIPMENT
                || reportDto.getDataType() == ReportDataType.RECEIPT_TRANSSHIPMENT) {

            return reportDto.getActType().getActionType();
        }
        throw new IllegalArgumentException("Unknown report data type: " + reportDto.getDataType());
    }

    private ActionType resolveActionType(ActionType currentActionType) {
        if (currentActionType == ActionType.RECEIPT) {
            return ActionType.DISPATCH;
        }
        if (currentActionType == ActionType.DISPATCH) {
            return ActionType.RECEIPT;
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
            ReportDataType reportDataType = selected.iterator().next().getDataType();
            Set<UUID> actIds = new HashSet<>();
            Set<UUID> salesOrderPositions = new HashSet<>();
            Set<ContractDto> salesOrders = new HashSet<>();

            selected.forEach(i -> {
                cargoTypes.add(i.getCargoType());
                mtrIds.add(i.getMtrId());
                actionTypes.add(extractActionType(i));
                shipmentConditionIds.add(i.getShipmentCondition().getId());
                transshipmentPointIds.add(i.getOperationPoint().getId());
                salesOrders.add(i.getSalesOrder());
                salesOrderPositions.add(i.getSalesOrderPositionsId());

                if (i.getDestinationPoint() != null) {
                    destinationPointIds.add(i.getDestinationPoint().getId());
                }
                if (reportDataType == ReportDataType.SHIPMENT) {
                    actIds.add(i.getId());
                }
            });

            if (!actIds.isEmpty()) {
                String shipmentsReceivedResult = allShipmentActsAvailableForReceipt(actIds);

                if (!(shipmentsReceivedResult == null)) {
                    messages.add(format(messagesBundle.getString("shipmentsWereAlreadyReceived"),
                            shipmentsReceivedResult));
                }

                boolean oppositeActsExist = shipmentService.oppositeActPositionsExist(
                        actIds, transshipmentFromShipment);

                if (oppositeActsExist) {
                    messages.add(messagesBundle.getString("selectedPositionsHaveOppositeNextActsThanCreated"));
                }
            }

            if (salesOrders.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentSalesOrder"));
            }

            if (salesOrderPositions.size() > 1) {
                messages.add(messagesBundle.getString("selectedPositionsWithDifferentSalesOrderPositions"));
            }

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
                    if (reportDataType != ReportDataType.SHIPMENT && transshipmentFromShipment) {
                        messages.add(messagesBundle.getString("selectedPositionsWithWrongReportDataType"));
                    }

                    if (cargoTypes.size() == 1 && cargoTypes.iterator().next() != CargoType.OIL_PRODUCT
                            && transshipmentFromShipment) {
                        messages.add(messagesBundle.getString("selectedPositionsWithWrongCargoType"));
                    }

                    if (destinationPointIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentDestinationPoints"));
                    }

                    if (shipmentConditionIds.size() > 1) {
                        messages.add(messagesBundle.getString("selectedPositionsWithDifferentShipmentConditions"));
                    } else {
                        selected.stream()
                                .findFirst()
                                .map(CargoMovementReportDto::getShipmentCondition)
                                .map(ShipmentConditionDto::getTransportationType)
                                .filter(t -> t == TransportationType.WATER)
                                .ifPresent(t -> {
                                    boolean selectedPositionsWithEmptyTanker = selected.stream()
                                            .anyMatch(s -> s.getTankerId() == null);
                                    if (selectedPositionsWithEmptyTanker) {
                                        messages.add(messagesBundle.getString("selectedPositionsWithEmptyTanker"));
                                    }
                                });
                    }
                }

                if (actionType == ActionType.RECEIPT && transshipmentPointIds.size() > 1) {
                    Set<TransportationRouteNodeData> transportHubs =
                            transportHubService.findTransportRouteNodes(transshipmentPointIds);
                    if (transportHubs.size() > 1) {
                        messages.add(
                                messagesBundle.getString("selectedPositionsWithDifferentTransportHubsOrPoints"));
                    }
                }
            }
        }

        return messages;
    }

    private String allShipmentActsAvailableForReceipt(Set<UUID> actIds) {
        Set<ShipmentDto> shipments = cargoMovementService.checkIfShipmentsWereReceived(actIds);

        if (shipments.isEmpty()) {
            return null;
        }

        return formatReceivedShipments(shipments);
    }

    private String formatReceivedShipments(Set<ShipmentDto> shipments) {
        StringJoiner formattedShipments = new StringJoiner(", ");

        for (ShipmentDto shipment : shipments) {
            String formattedShipment = shipment.getVehicleNumber() == null
                    ? String.format("№ %s", shipment.getWaybillNumber())
                    : String.format("%s (№ %s)", shipment.getVehicleNumber(), shipment.getWaybillNumber());

            formattedShipments.add(formattedShipment);
        }
        return formattedShipments.toString();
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
            if (preset) {
                setOperationPointValues(selectedItems.get(0));
            }

        } else {
            shipmentCondition = null;
        }
    }

    public void onTankerLoadPositionInfluencingFieldsChange() {
        tankerLoadPosition = null;

        if (preset) {
            updateTankerloadPositions();
        }
    }

    public boolean isAdditionalPresetFieldsAvailable() {
        if (actType == null || shipmentCondition == null) {
            return false;
        }
        return preset && actType.getActionType() == ActionType.DISPATCH && shipmentCondition.isSea();
    }

    public TransshipmentActDto createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createTransshipmentActPopup')).close();");

        if (preset) {
            List<TransshipmentActPositionDto> positions;

            if (actType.getActionType().equals(ActionType.DISPATCH)) {
                if (shipmentCondition.isSea()) {
                    draft.setMaterial(mtr);
                    draft.setTanker(tankerLoadPosition.getTankerload().getTanker());
                    draft.setDate(date);
                }

                if (operationPoint != null) {
                    draft.setTransshipmentPoint(operationPoint);
                }
            }

            val transshipmentActResult = cargoMovementService.buildPositions(
                    selectedItems,
                    tankerLoadPosition,
                    actType,
                    ccdRows,
                    shipmentCondition,
                    transshipmentFromShipment);

            positions = transshipmentActResult.getPositions();

            draft.setActType(actType);
            draft.setShipmentCondition(shipmentCondition);
            draft.setPositions(positions);

            positions.forEach(p -> p.setTransshipmentAct(draft));

            val message = transshipmentActResult.getErrorMessage();
            if (!StringUtils.isBlank(message)) {
                Toasts.showError(messagesBundle.getString(message));
            }

            if (transshipmentActResult.getFormattedActsLeft() != null) {
                Toasts.showInfo(format(messagesBundle.getString("transshipmentActWasCompletelyShipped"),
                        transshipmentActResult.getFormattedActsLeft()), Duration.ofSeconds(10));
            }

            return draft;
        } else {
            return TransshipmentActDto.builder()
                    .actType(actType)
                    .cargoType(cargoType)
                    .shipmentCondition(shipmentCondition)
                    .build();
        }
    }

    public boolean isTotalMassDisabled() {
        return CollectionUtils.isEmpty(ccdRows)
                || ccdRows.stream()
                    .map(CustomCargoDeclarationRow::getSelectedMass)
                    .anyMatch(Objects::nonNull);
    }

    public void onTotalMassChange() {
        ccdRows.forEach(m -> m.setSelectedMass(null));

        BigDecimal positionsTotalAmountByFifo = BigDecimal.ZERO;
        for (CustomCargoDeclarationRow row : ccdRows) {
            BigDecimal nextIterationTotal = positionsTotalAmountByFifo.add(row.getAvailableMass());

            if (nextIterationTotal.compareTo(totalMass) >= 0) {
                row.setSelectedMass(totalMass.subtract(positionsTotalAmountByFifo));
                break;
            } else {
                positionsTotalAmountByFifo = nextIterationTotal;
                row.setSelectedMass(row.getAvailableMass());
            }
        }
    }

    public void onSelectByFifoChange() {
        ccdRows.forEach(m -> m.setSelectedMass(null));
        totalMass = null;
    }

    public void onSelectedMassChange() {
        totalMass = getTotalSelectedMass();
    }

    public BigDecimal getTotalAvailableMass() {
        return getTotal(CustomCargoDeclarationRow::getAvailableMass);
    }

    public BigDecimal getTotalSelectedMass() {
        return getTotal(CustomCargoDeclarationRow::getSelectedMass);
    }

    private BigDecimal getTotal(Function<CustomCargoDeclarationRow, BigDecimal> mapper) {
        return ccdRows.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
