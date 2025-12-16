package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActDataProvider;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.FifoDistributionGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionBuildingParameters;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionsResultDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.cargomovement.validation.ActCreationValidationHelper;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.ShipmentNamingHelper;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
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
    final TransportHubService transportHubService;
    final TankerService tankerService;
    final ContractService contractService;
    final TransshipmentActService transshipmentActService;
    final TransshipmentActDataProvider actDataProvider;
    final InventoryService inventoryService;
    final RouteNodeService routeNodeService;
    final ActCreationValidationHelper validationHelper;
    final ShipmentNamingHelper shipmentNamingHelper;
    final DocumentInfoNamingHelper documentInfoNamingHelper;

    @Getter
    @Setter
    boolean selectedByFifo;

    @Getter
    @Setter
    boolean filterByShipmentVehicle;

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
    MaterialTechnicalResourceNodeDto mtr;

    @Getter
    @Setter
    List<RouteNodeDto> operationPoints;

    @Getter
    @Setter
    RouteNodeDto operationPoint;

    /**
     * Текущий режим отчета.
     */
    ReportDataType currentReportDataType;

    @Getter
    boolean preset;

    @Getter
    boolean shipmentConditionPreset;

    @Getter
    boolean technicalTransshipmentShift;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @Getter
    List<TransshipmentActTypeDto> actTypes;

    /**
     * Номера ТС отгрузки из фильтра в РМ.
     */
    List<String> shipmentVehicleNumbers;

    @Getter
    @Setter
    List<CargoMovementReportDto> selectedItems;

    /**
     * Позиции актов приема с остатками к распределению.
     */
    List<TransshipmentActPositionDto> preprocessedPositions;

    /**
     * Позиции излишков, приравненные к позициям актов приема.
     */
    List<TransshipmentActPositionDto> basedOnSurplusPositions;

    /**
     * Группы позиций к распределению по FIFO.
     */
    @Getter
    final List<FifoDistributionGroup> fifoGroups = new ArrayList<>();

    TransshipmentActDto draft;

    public boolean prepare() {
        actTypes = transshipmentActTypesKeeper.getValues();
        cargoType = null;
        shipmentCondition = null;
        actType = null;
        date = null;
        mtr = null;
        operationPoint = null;
        operationPoints = Collections.emptyList();
        selectedItems = Collections.emptyList();

        preset = false;
        shipmentConditionPreset = false;
        shipmentConditions = Collections.emptyList();
        currentReportDataType = null;
        technicalTransshipmentShift = false;

        fillShipmentVehicleNumbers(null);
        fillFifoInfo();
        return true;
    }

    public boolean preparePreset(List<CargoMovementReportDto> selected,
                                 String shipmentVehicleNumber) {
        technicalTransshipmentShift = false;
        selectedItems = selected;
        StringJoiner messages = validateSelectedActs(selectedItems);

        if (messages.length() > 0) {
            ToastAssistant.showError(messages.toString());
            return false;
        }

        preset = true;

        CargoMovementReportDto reportDto = selectedItems.get(0);
        currentReportDataType = reportDto.getDataType();

        fillShipmentVehicleNumbers(shipmentVehicleNumber);
        fillFifoInfo();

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
            transshipmentPoint = reportDto.getOperationPoint();

            shipmentConditionPreset = false;
            shipmentCondition = null;
            shipmentConditions = Collections.emptyList();
            actType = null;
        }

        cargoType = reportDto.getCargoType();
        mtr = materialTechnicalResourceNodeService.get(reportDto.getMaterialTechnicalResource().getId());
        ContractDto salesOrder = reportDto.getSalesOrder() != null && reportDto.getSalesOrder().getId() != null
                ? contractService.get(reportDto.getSalesOrder().getId())
                : null;
        ContractPositionDto salesOrderPosition = reportDto.getSalesOrderPositionsId() != null
                ? contractService.getPosition(reportDto.getSalesOrderPositionsId())
                : null;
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
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .tanker(tanker)
                .build();

        return true;
    }

    public boolean prepareTechnicalTransshipmentShiftPreset(List<CargoMovementReportDto> selected) {
        technicalTransshipmentShift = true;
        selectedItems = selected;

        StringJoiner messages = validateSelectedActs(selectedItems);

        if (messages.length() > 0) {
            ToastAssistant.showError(messages.toString());
            return false;
        }

        preset = true;
        operationPoint = null;

        CargoMovementReportDto reportDto = selectedItems.get(0);
        currentReportDataType = reportDto.getDataType();

        fillShipmentVehicleNumbers(null);
        fillFifoInfo();

        actTypes = transshipmentActTypesKeeper.getValuesByActionType(ActionType.DISPATCH);

        shipmentConditionPreset = false;
        shipmentCondition = reportDto.getShipmentCondition();
        shipmentConditions = List.of(shipmentCondition);

        actType = actTypes.stream()
                .filter(t -> t.getShipmentConditions().contains(shipmentCondition))
                .findFirst()
                .orElseThrow();

        cargoType = reportDto.getCargoType();
        mtr = materialTechnicalResourceNodeService.get(reportDto.getMaterialTechnicalResource().getId());

        RouteNodeDto transshipmentPoint = !CollectionUtils.isEmpty(reportDto.getShipmentPoints())
                ? routeNodeService.get(reportDto.getShipmentPoints().get(0).getId())
                : null;
        RouteNodeDto destinationPoint = reportDto.getDestinationPoint() != null
                ? routeNodeService.get(reportDto.getDestinationPoint().getId())
                : null;

        draft = TransshipmentActDto.builder()
                .cargoType(cargoType)
                .material(mtr)
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .technicalTransshipmentShift(true)
                .build();

        return true;
    }

    private void fillShipmentVehicleNumbers(String shipmentVehicleNumber) {
        if (currentReportDataType == ReportDataType.TRANSSHIPMENT
                || currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {

            shipmentVehicleNumbers = Optional.ofNullable(StringUtils.split(strip(shipmentVehicleNumber),
                            Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX))
                    .stream()
                    .flatMap(Collection::stream)
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());
        } else {
            shipmentVehicleNumbers = Collections.emptyList();
        }

        // Ставим активность флажку "С учетом ТС отгрузки" только если фильтр заполнен
        filterByShipmentVehicle = !isEmptyShipmentVehicleNumbers();
    }

    public boolean isEmptyShipmentVehicleNumbers() {
        return CollectionUtils.isEmpty(shipmentVehicleNumbers);
    }

    private void fillFifoInfo() {
        selectedByFifo = false;

        fillPreprocessedPositions();
        fillBasedOnSurplusPositions();
        fillFifoGroups();
    }

    private void fillPreprocessedPositions() {
        preprocessedPositions = Collections.emptyList();

        if (currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            // Заполнение строк с ГТД
            var actIds = selectedItems.stream()
                    .map(CargoMovementReportDto::getId)
                    .collect(Collectors.toSet());

            TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                    .ids(actIds)
                    .build();

            // Получение неудаленных позиций выбранных актов с проставлением нынешнего акта
            // в роли "предыдущего" плеча для группировки при расчете остатков.
            preprocessedPositions = transshipmentActService.getActs(searchCriteria)
                    .stream()
                    .flatMap(a -> a.getPositions().stream())
                    .filter(p -> !p.isDeleted())
                    .peek(p -> p.setPreviousTransshipmentAct(p.getTransshipmentAct()))
                    .collect(Collectors.toList());

            preprocessedPositions = cargoMovementService.calculatePositionsVolumes(actIds, preprocessedPositions);
        }
    }

    private void fillBasedOnSurplusPositions() {
        basedOnSurplusPositions = Collections.emptyList();

        if (currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            // Заполнение строк с излишками
            // Условия поиска позиций инвентаризации:
            // - Тип "Излишек"
            // - Пункт перевалки актов инвентаризации находится в одном транспортном хабе с Узлом операции
            // выбранных актов приема или равен ему, если транспортного хаба нет
            // - Продукт позиций акта инвентаризации = Продукту выбранных актов приема
            var item = selectedItems.get(0);
            var inventoryPositionSearchCriteria = new InventorySurplusBalanceSearchCriteria(
                    item.getOperationPoint().getId(),
                    item.getMaterialTechnicalResource().getId(),
                    CargoType.OIL_PRODUCT,
                    null,
                    null,
                    null);

            basedOnSurplusPositions = inventoryService.getInventorySurplusBalance(inventoryPositionSearchCriteria)
                    .stream()
                    .map(actDataProvider::buildPositionBySurplus)
                    .collect(Collectors.toList());
        }
    }

    private void fillFifoGroups() {
        fifoGroups.clear();
        totalMass = null;

        if (currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            // Формирование групп на основании позиций актов приема
            fifoGroups.addAll(preprocessedPositions.stream()
                    .filter(this::shouldFilterPositionByVehicleNumber)
                    .collect(Collectors.groupingBy(
                            p -> Optional.ofNullable(p.getCustomsCargoDeclaration()),
                            Collectors.toList()
                    ))
                    .entrySet()
                    .stream()
                    .map(FifoDistributionGroup::new)
                    .collect(Collectors.toList()));

            // Если не включен фильтр по ТС отгрузки - пытаемся сформировать группы на основании излишков
            if (!filterByShipmentVehicle) {
                fifoGroups.addAll(basedOnSurplusPositions.stream()
                        .map(FifoDistributionGroup::new)
                        .collect(Collectors.toList()));
            }

            Collections.sort(fifoGroups);
        }
    }

    /**
     * Метод проверяет необходимо ли фильтровать позиции по номеру транспортного средства в отгрузке.
     */
    private boolean shouldFilterPositionByVehicleNumber(TransshipmentActPositionDto position) {
        return !filterByShipmentVehicle || position.isMatchedByVehicleNumber(shipmentVehicleNumbers);
    }

    private <T> boolean hasUniqueFields(Collection<CargoMovementReportDto> selected,
                                        Function<CargoMovementReportDto, T> mapper) {
        return selected.stream()
                .map(mapper)
                .distinct()
                .count() == 1;
    }

    private void setOperationPointValues(CargoMovementReportDto reportDto) {
        RouteNodeDto operationPoint = routeNodeService.get(reportDto.getOperationPoint().getId());

        operationPoints = transportHubService.findTransshipmentUnitsFor(operationPoint,
                shipmentCondition.getCode(),
                reportDto.getCargoType());

        if (operationPoints.isEmpty()) {
            operationPoints = List.of(operationPoint);
        }
        this.operationPoint = operationPoints.get(0);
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
        StringJoiner messages = new StringJoiner(LINE_BREAK);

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
            Set<UUID> ids = new HashSet<>();
            Set<UUID> salesOrderPositions = new HashSet<>();
            Set<ContractDto> salesOrders = new HashSet<>();

            selected.forEach(i -> {
                cargoTypes.add(i.getCargoType());
                mtrIds.add(i.getMaterialTechnicalResource().getId());
                actionTypes.add(extractActionType(i));
                shipmentConditionIds.add(i.getShipmentCondition().getId());
                transshipmentPointIds.add(i.getOperationPoint().getId());
                salesOrders.add(i.getSalesOrder());
                salesOrderPositions.add(i.getSalesOrderPositionsId());

                if (i.getDestinationPoint() != null) {
                    destinationPointIds.add(i.getDestinationPoint().getId());
                }
                ids.add(i.getId());
            });

            if (reportDataType == ReportDataType.SHIPMENT) {
                String receivedShipmentsValidationResult = validationHelper.validateReceivedShipments(ids);
                if (!StringUtils.isBlank(receivedShipmentsValidationResult)) {
                    messages.add(format(messagesBundle.getString("shipmentsWereAlreadyReceived"),
                            receivedShipmentsValidationResult));
                }

                boolean oppositeActsExist = transshipmentActService.oppositeActPositionsExist(
                        ids, technicalTransshipmentShift);
                if (oppositeActsExist) {
                    messages.add(messagesBundle.getString("selectedPositionsHaveOppositeNextActsThanCreated"));
                }

                String deletedShipmentsValidationResult = validationHelper.validateDeletedShipments(ids);
                if (!StringUtils.isBlank(deletedShipmentsValidationResult)) {
                    messages.add(format(messagesBundle.getString("unableToCreateDocumentBasedOnDeletedShipments"),
                            deletedShipmentsValidationResult));
                }

            } else {
                String missingShipmentsOrSurplusValidationResult =
                        validationHelper.validateMissingShipmentsOrSurplus(ids);
                if (!StringUtils.isBlank(missingShipmentsOrSurplusValidationResult)) {
                    messages.add(format(messagesBundle.getString("selectedActsPositionsMustHaveShipmentAndSurplus"),
                            missingShipmentsOrSurplusValidationResult));
                }

                String actsWithDeletedShipmentsValidationResult =
                        validationHelper.validateActsWithDeletedShipments(ids);
                if (!StringUtils.isBlank(actsWithDeletedShipmentsValidationResult)) {
                    messages.add(format(messagesBundle.getString("unableToCreateDocumentWithDeletedShipments"),
                            actsWithDeletedShipmentsValidationResult));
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
            } else if (cargoTypes.size() == 1 && cargoTypes.iterator().next() != CargoType.OIL_PRODUCT) {
                messages.add(messagesBundle.getString("selectedPositionsWithWrongCargoType"));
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
                    if (reportDataType != ReportDataType.SHIPMENT && technicalTransshipmentShift) {
                        messages.add(messagesBundle.getString("selectedPositionsWithWrongReportDataType"));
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
                    Collection<TransportationRouteNodeData> transportHubs =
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

    public boolean isAdditionalPresetFieldsAvailable() {
        return actType != null
                && shipmentCondition != null
                && preset
                && actType.isDispatch()
                && shipmentCondition.isSea();
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> createAct() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createTransshipmentActPopup')).close();");

        if (preset) {
            List<TransshipmentActPositionDto> positions;

            if (actType.isDispatch()) {
                if (shipmentCondition.isSea()) {
                    draft.setMaterial(mtr);
                    draft.setDate(date);
                }

                if (operationPoint != null) {
                    draft.setTransshipmentPoint(operationPoint);
                }
            }

            // В случае, если в поле "С учетом отгрузки ТС" не стоит галка, то очищаем список,
            // чтобы отключить фильтрацию при создании позиций.
            if (!filterByShipmentVehicle) {
                shipmentVehicleNumbers = Collections.emptyList();
            }

            List<UUID> ids = selectedItems.stream()
                    .map(CargoMovementReportDto::getId)
                    .collect(Collectors.toList());

            var parameters = TransshipmentActPositionBuildingParameters.builder()
                    .ids(ids)
                    .actType(actType)
                    .shipmentCondition(shipmentCondition)
                    .technicalTransshipmentShift(technicalTransshipmentShift)
                    .currentReportDataType(currentReportDataType)
                    .fifoGroups(fifoGroups)
                    .shipmentVehicleNumbers(shipmentVehicleNumbers)
                    .build();

            val positionsBuildResult = cargoMovementService.buildPositions(parameters);

            positions = positionsBuildResult.getPositions();

            draft.setActType(actType);
            draft.setShipmentCondition(shipmentCondition);
            draft.setPositions(positions);
            positions.forEach(p -> p.setTransshipmentAct(draft));
            showShippedDocumentsInfoMessage(positionsBuildResult);

            return EditableData.of(draft);
        } else {
            return EditableData.of(TransshipmentActDto.builder()
                    .actType(actType)
                    .cargoType(cargoType)
                    .shipmentCondition(shipmentCondition)
                    .build());
        }
    }

    public boolean isTotalMassDisabled() {
        return CollectionUtils.isEmpty(fifoGroups)
                || fifoGroups.stream()
                    .map(FifoDistributionGroup::getSelectedMass)
                    .anyMatch(Objects::nonNull);
    }

    /**
     * Обработчик изменения общего поля "Масса, т". <br>
     * При изменении общей массы происходит её разбиение по позициям всех групп по FIFO в порядке сортировки. <br>
     * Позицию акта можно разбить частично. <br>
     * Позицию излишка можно разбить только полностью.
     */
    public void onTotalMassChange() {
        @Value
        class PositionWrapper {
            FifoDistributionGroup group;
            TransshipmentActPositionDto position;

            public boolean isBasedOnSurplus() {
                return group.isBasedOnSurplus();
            }

            public BigDecimal getVolume() {
                return position.getAmount().getValue();
            }

            public void setSelectedMass(BigDecimal selectedMass) {
                position.setSelectedMass(selectedMass);
            }
        }

        // Сортируем позиции актов и излишки, не привязываясь к группе
        var positions = fifoGroups.stream()
                .flatMap(group -> group.getPositions().stream()
                        .peek(p -> p.setSelectedMass(null))
                        .map(p -> new PositionWrapper(group, p)))
                .sorted((pw1, pw2) -> TransshipmentActPositionComparatorProvider.getPositionComparator()
                        .compare(pw1.getPosition(), pw2.getPosition()))
                .collect(Collectors.toList());

        BigDecimal positionsTotalAmountByFifo = BigDecimal.ZERO;
        for (PositionWrapper pw : positions) {
            BigDecimal nextIterationTotal = positionsTotalAmountByFifo.add(pw.getVolume());

            if (nextIterationTotal.compareTo(totalMass) >= 0) {
                // Если позиция акта - можем отгрузить ее частично
                // Если позиция излишка - можем отгрузить ее только полностью
                if (!pw.isBasedOnSurplus()) {
                    pw.setSelectedMass(totalMass.subtract(positionsTotalAmountByFifo));
                    break;
                }
            } else {
                positionsTotalAmountByFifo = nextIterationTotal;
                pw.setSelectedMass(pw.getVolume());
            }
        }

        // Проставляем суммарное значение Подобрано, т. для всей группы в случае, если оно отлично от 0
        fifoGroups.forEach(group ->
                group.setSelectedMass(group.getPositionsSelectedMass().signum() == 0
                        ? null
                        : group.getPositionsSelectedMass()));

        // Обновляем поле "Масса, т" в случае если требуемая масса разбилась не полностью
        totalMass = getTotalSelectedMass();
    }

    public boolean isFifoEnabled() {
        return currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT;
    }

    public boolean isFilterByShipmentVehicleEnabled() {
        return currentReportDataType == ReportDataType.TRANSSHIPMENT
                || currentReportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT;
    }

    public void onSelectByFifoChange() {
        // Проставляем null в подобранные массы групп и их позиций, а также общее поле "Масса, т"
        fifoGroups.stream()
                .peek(group -> group.setSelectedMass(null))
                .flatMap(group -> group.getPositions().stream())
                .forEach(p -> p.setSelectedMass(null));

        totalMass = null;
    }

    /**
     * Обработчик изменения строки "Подобрано, т" <br>
     * Распределение масс по FIFO происходит в рамках своей группы. <br>
     * Позицию излишка, как и позицию акта можно разбить частично. <br>
     * При этом при обработке групп на основе излишка необязательно использовать FIFO,
     * т.к. в данном случае одна группа соответствует одной позиции.
     */
    public void onSelectedMassChange(FifoDistributionGroup currentGroup) {
        currentGroup.getPositions()
                .forEach(p -> p.setSelectedMass(null));

        BigDecimal selectedMass = currentGroup.getSelectedMass();

        if (selectedMass != null) {

            if (currentGroup.isBasedOnSurplus()) {
                currentGroup.getMostPriorityPosition().setSelectedMass(selectedMass);
            } else {
                currentGroup.getPositions()
                        .sort(TransshipmentActPositionComparatorProvider.getPositionComparator());

                BigDecimal positionsTotalAmountByFifo = BigDecimal.ZERO;

                for (TransshipmentActPositionDto position : currentGroup.getPositions()) {
                    BigDecimal nextIterationTotal = positionsTotalAmountByFifo
                            .add(position.getAmount().getValue());

                    if (nextIterationTotal.compareTo(selectedMass) >= 0) {
                        position.setSelectedMass(selectedMass.subtract(positionsTotalAmountByFifo));
                        break;
                    } else {
                        positionsTotalAmountByFifo = nextIterationTotal;
                        position.setSelectedMass(position.getAmount().getValue());
                    }
                }
            }
        }

        totalMass = getTotalSelectedMass();
    }

    public void onFilterByShipmentVehicleChange() {
        fillFifoGroups();
    }

    public BigDecimal getTotalAvailableMass() {
        return getTotal(FifoDistributionGroup::getAvailableMass);
    }

    public BigDecimal getTotalSelectedMass() {
        return getTotal(FifoDistributionGroup::getSelectedMass);
    }

    private BigDecimal getTotal(Function<FifoDistributionGroup, BigDecimal> mapper) {
        return fifoGroups.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void showShippedDocumentsInfoMessage(TransshipmentActPositionsResultDto result) {
        showShippedDocumentsInfoMessage(result.getShipments(), shipmentNamingHelper::getShipmentName);
        showShippedDocumentsInfoMessage(result.getActs(), acts -> documentInfoNamingHelper.getName(acts, COMMA));
    }

    private <T> void showShippedDocumentsInfoMessage(Collection<T> items, Function<Collection<T>, String> formatter) {
        if (!CollectionUtils.isEmpty(items)) {
            ToastAssistant.showInfo(format(messagesBundle.getString("transshipmentActWasCompletelyShipped"),
                    formatter.apply(items)));
        }
    }
}
