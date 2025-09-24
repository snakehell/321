package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.FifoDistributionGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.PositionRemainsCalculationGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionBuildingParameters;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionsResultDto;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementExcelExportType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementService {
    TransshipmentActsReportQuery transshipmentActsReportQuery;
    ShipmentActsReportQuery shipmentActsReportQuery;
    CargoMovementPrintedFormQuery cargoMovementPrintedFormQuery;
    CargoMovementCustomizablePrintedFormQuery cargoMovementCustomizablePrintedFormQuery;
    ShipmentService shipmentService;
    TransshipmentActService transshipmentActService;
    UomService uomService;
    InventoryService inventoryService;

    public CargoMovementPrintedForm getPrintedForms(@NotNull CargoMovementSearchCriteria searchCriteria) {
        return cargoMovementPrintedFormQuery.perform(searchCriteria);
    }

    public CargoMovementPrintedForm getCustomizablePrintedForm(@NonNull CargoMovementSearchCriteria searchCriteria,
                                                               @NonNull CargoMovementExcelExportType exportType) {

        return cargoMovementCustomizablePrintedFormQuery.perform(searchCriteria, exportType);
    }

    public List<CargoMovementReportDto> getReports(@NotNull CargoMovementSearchCriteria cargoMovementSearchCriteria) {
        ReportDataType dataType = cargoMovementSearchCriteria.getReportDataType();

        if (dataType == ReportDataType.SHIPMENT) {
            return shipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        if (dataType == ReportDataType.TRANSSHIPMENT || dataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            return transshipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        return Collections.emptyList();
    }

    /**
     * Метод для формирования позиций в попапе для создания актов.
     */
    public TransshipmentActPositionsResultDto buildPositions(
            @NonNull TransshipmentActPositionBuildingParameters parameters) {

        if (CollectionUtils.isEmpty(parameters.getIds())) {
            throw new IllegalArgumentException("Ids list can not be null or empty");
        }

        ReportDataType dataType = parameters.getCurrentReportDataType();
        if (dataType == ReportDataType.SHIPMENT) {
            var result = buildActPositionsFromShipments(parameters);
            result.setPositions(positionsUnification(result));
            return result;
        }

        if (dataType == ReportDataType.TRANSSHIPMENT || dataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            var result = buildActPositionsFromActs(parameters);
            result.setPositions(positionsUnification(result));
            return result;
        }
        return new TransshipmentActPositionsResultDto(Collections.emptyList());
    }

    private List<TransshipmentActPositionDto> positionsUnification(TransshipmentActPositionsResultDto result) {
        return new ArrayList<>(result.getPositions()
                .stream()
                .collect(Collectors.toMap(
                        TransshipmentActPositionGroup::new,
                        Function.identity(),
                        this::createCombinedPosition
                ))
                .values());
    }

    private TransshipmentActPositionDto createCombinedPosition(TransshipmentActPositionDto existingPosition,
                                                               TransshipmentActPositionDto newPosition) {
        BigDecimal totalAmount = existingPosition.getAmount().getValue().add(newPosition.getAmount().getValue());

        existingPosition.setAmount(AmountDto.builder()
                .value(totalAmount)
                .uom(existingPosition.getAmount().getUom())
                .build());

        return existingPosition;
    }

    private TransshipmentActPositionsResultDto buildActPositionsFromShipments(
            TransshipmentActPositionBuildingParameters parameters) {

        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
        val shipmentsRelatedPositions =
                shipmentService.getNextActsPositions(parameters.getIds(), parameters.isTransshipmentFromShipment());
        ShipmentSearchCriteria searchCriteria = ShipmentSearchCriteria.builder()
                .ids(parameters.getIds())
                .build();

        List<ShipmentDto> shipments = shipmentService.getAll(searchCriteria);

        List<TransshipmentActPositionDto> positions = shipments
                .stream()
                .map(shipment -> {
                    BigDecimal value = calculatePositionVolume(shipment, shipmentsRelatedPositions.get(shipment));

                    return TransshipmentActPositionDto.builder()
                            .id(UUID.randomUUID())
                            .shipment(shipment)
                            .customsCargoDeclaration(shipment.getCcd())
                            .amount(AmountDto.builder()
                                    .uom(uom)
                                    .value(value)
                                    .build())
                            .build();
                })
                .filter(p -> p.getAmount().getValue().signum() > 0)
                .collect(Collectors.toList());

        List<ShipmentDto> leftActs = findLeftShipmentActs(positions, shipments);

        return TransshipmentActPositionsResultDto.ofShipment(positions, leftActs);
    }

    private BigDecimal calculatePositionVolume(ShipmentDto shipment, List<TransshipmentActPositionDto> nextPositions) {
        if (CollectionUtils.isEmpty(nextPositions)) {
            return shipment.getWeight();
        }

        return shipment.getWeight().subtract(
                nextPositions.stream()
                        .map(TransshipmentActPositionDto::getAmount)
                        .filter(Objects::nonNull)
                        .map(a -> a.getValue().multiply(UomUtils.getConversionRate(a.getUom().getCode(), TON)))
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private TransshipmentActPositionsResultDto buildActPositionsFromActs(
            TransshipmentActPositionBuildingParameters parameters) {

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(parameters.getIds())
                .build();
        List<TransshipmentActDto> acts = transshipmentActService.getActs(searchCriteria);

        return parameters.getActType().getActionType().equals(ActionType.DISPATCH)
                ? buildPositionsWithVolumes(acts, parameters)
                : buildFilteredPositionsWithInitialVolumes(acts, parameters);
    }

    private TransshipmentActPositionsResultDto buildPositionsWithVolumes(
            List<TransshipmentActDto> acts,
            TransshipmentActPositionBuildingParameters parameters) {

        var fifoGroups = parameters.getFifoGroups();

        if (isSelectedByFifo(fifoGroups)) {
            var positionsByFifo = fifoGroups.stream()
                    .flatMap(group -> group.getPositions().stream()
                            .flatMap(basePosition ->
                                    buildNextActPositions(parameters, List.of(basePosition))
                                            .stream()
                                            .peek(newPosition -> applySelectedMass(basePosition, newPosition))
                            )
                    )
                    .filter(newPosition -> newPosition.getSelectedMass() != null)
                    .collect(Collectors.toList());

            return new TransshipmentActPositionsResultDto(positionsByFifo);
        }

        var preprocessedPositions = getFilteredPositions(acts, parameters)
                .stream()
                .peek(p -> p.setPreviousTransshipmentAct(p.getTransshipmentAct()))
                .collect(Collectors.toList());

        var actsIds = acts.stream()
                .map(TransshipmentActDto::getId)
                .collect(Collectors.toSet());

        var positions = calculatePositionsVolumes(actsIds, preprocessedPositions);
        positions = buildPositionsWithInitialVolumes(positions, parameters);

        List<TransshipmentActDto> leftActs = findLeftTransshipmentActs(positions, acts);

        return TransshipmentActPositionsResultDto.ofTransshipment(positions, leftActs);
    }

    /**
     * Проставляем новой позиции подобранный объем.
     * @param basePosition - Позиция, на основании которой создается новая.
     * @param newPosition - Новая позиция создаваемого акта.
     */
    private void applySelectedMass(TransshipmentActPositionDto basePosition,
                                   TransshipmentActPositionDto newPosition) {
        newPosition.setSelectedMass(basePosition.getSelectedMass());

        if (basePosition.getSelectedMass() != null) {
            newPosition.setAmount(AmountDto.builder()
                    .value(basePosition.getSelectedMass())
                    .uom(newPosition.getAmount().getUom())
                    .build());
        }
    }

    private boolean isSelectedByFifo(List<FifoDistributionGroup> fifoGroups) {
        return fifoGroups.stream()
                .map(FifoDistributionGroup::getSelectedMass)
                .anyMatch(Objects::nonNull);
    }

    private List<TransshipmentActPositionDto> getFilteredPositions(
            List<TransshipmentActDto> acts,
            TransshipmentActPositionBuildingParameters parameters) {

        var shipmentVehicleNumbers = parameters.getShipmentVehicleNumbers();
        return acts.stream()
                .flatMap(act -> act.getPositions().stream()
                        .filter(position -> !position.isDeleted())
                        .filter(position -> CollectionUtils.isEmpty(shipmentVehicleNumbers)
                                || position.isMatchedByVehicleNumber(shipmentVehicleNumbers)))
                .collect(Collectors.toList());
    }

    private TransshipmentActPositionsResultDto buildFilteredPositionsWithInitialVolumes(
            List<TransshipmentActDto> acts,
            TransshipmentActPositionBuildingParameters parameters) {

        var filteredPositions = getFilteredPositions(acts, parameters);
        return new TransshipmentActPositionsResultDto(buildPositionsWithInitialVolumes(filteredPositions, parameters));
    }

    /**
     * Метод создает позиции акта для типа груза Нефтепродукты.
     * Используется в попапе создания акта.
     *
     * @param positions                 Список позиций, на основе которых создается новый ПД
     * @param parameters                Параметры для формирования позиций
     * @return список созданных позиций нового акта
     */
    private List<TransshipmentActPositionDto> buildPositionsWithInitialVolumes(
            List<TransshipmentActPositionDto> positions,
            TransshipmentActPositionBuildingParameters parameters) {

        return positions.stream()
                .map(position -> buildNextActPosition(
                        parameters,
                        position,
                        position.getTransshipmentAct()))
                .collect(Collectors.toList());
    }

    private List<TransshipmentActPositionDto> buildNextActPositions(
            TransshipmentActPositionBuildingParameters parameters,
            List<TransshipmentActPositionDto> positions) {

        return positions.stream()
                .map(position -> buildNextActPosition(
                        parameters,
                        position,
                        position.getTransshipmentAct()))
                .collect(Collectors.toList());
    }

    private TransshipmentActPositionDto buildNextActPosition(TransshipmentActPositionBuildingParameters parameters,
                                                             TransshipmentActPositionDto position,
                                                             TransshipmentActDto previousAct) {
        return TransshipmentActPositionDto.builder()
                .id(UUID.randomUUID())
                .previousTransshipmentAct(previousAct)
                .shipment(position.getShipment())
                .planBatch(!parameters.getShipmentCondition().isPipe()
                        && parameters.getActType().getActionType() == ActionType.DISPATCH
                            ? null
                            : position.getPlanBatch())
                .inventorySurplus(position.getInventorySurplus())
                .inventoryPositionSurplus(position.getInventoryPositionSurplus())
                .customsCargoDeclaration(position.getCustomsCargoDeclaration())
                .amount(copy(position.getAmount()))
                .additionalAmounts(position.getAdditionalAmounts()
                        .stream()
                        .map(this::copy)
                        .collect(Collectors.toCollection(ArrayList::new)))
                .build();
    }

    /**
     * Метод расчета остатка позиции на основе их группировки по акту, первичной отгрузке и излишку.
     *
     * @param actsIds      идентификаторы актов, на основе которых создаем новую запись
     * @param positions    список позиций с нерассчитанным остатком
     * @return список позиций с рассчитанным остатком
     */
    public List<TransshipmentActPositionDto> calculatePositionsVolumes(Set<UUID> actsIds,
                                                                       List<TransshipmentActPositionDto> positions) {
        // Формируем группы позиций, принадлежащих одному акту,
        // у которых совпадают первичная отгрузка и излишек.
        var groups = positions.stream()
                .map(PositionRemainsCalculationGroup::new)
                .collect(Collectors.toSet());

        // Получаем id исходных позиций для получения информации о списаниях
        var sourceIds = positions.stream()
                .map(TransshipmentActPositionDto::getId)
                .collect(Collectors.toSet());

        var shortageAllocations = inventoryService.getAllocationsByTransshipmentActPositionIds(sourceIds);
        var nextActsPositions = transshipmentActService.getNextActsPositions(actsIds);

        groups.forEach(group -> {
            // Получаем список текущих позиций, принадлежащих группе
            group.getCurrentPositions()
                    .addAll(filterPositionsByGroup(group, positions));

            // Получаем список позиций "следующего" плеча, принадлежащих группе
            group.getNextPositions()
                    .addAll(filterPositionsByGroup(group, nextActsPositions));

            var groupIds = group.getCurrentPositions()
                    .stream()
                    .map(TransshipmentActPositionDto::getId)
                    .collect(Collectors.toSet());

            // Получаем список списаний, относящихся к позициям акта в текущей группе
            group.getShortageAllocations()
                    .addAll(shortageAllocations.stream()
                            .filter(sa -> groupIds.contains(sa.getTransshipmentActPosition().getId()))
                            .collect(Collectors.toList()));

            // Формируем список полностью отгруженных позиций,
            // для неотгруженных считаем их остаток
            group.getShippedVolume()
                    .ifPresent(shippedVolume -> {

                        group.getCurrentPositions()
                                .sort(TransshipmentActPositionComparatorProvider.getPositionComparator());

                        BigDecimal remainingShippedVolume = shippedVolume;
                        List<TransshipmentActPositionDto> shippedPositions = new ArrayList<>();

                        for (TransshipmentActPositionDto position : group.getCurrentPositions()) {
                            BigDecimal positionAmount = position.getAmount().getValue();
                            if (remainingShippedVolume.compareTo(positionAmount) >= 0) {
                                // Отгружено достаточно для полной отгрузки позиции
                                shippedPositions.add(position);
                                remainingShippedVolume = remainingShippedVolume.subtract(positionAmount);
                            } else {
                                // Отгружено недостаточно, записываем остаток
                                position.setAmount(AmountDto.builder()
                                        .value(positionAmount.subtract(remainingShippedVolume))
                                        .uom(position.getAmount().getUom())
                                        .build());
                                break;
                            }
                        }

                        // Убираем из рассмотрения полностью отгруженные позиции
                        group.getCurrentPositions()
                                .removeAll(shippedPositions);
                    });
        });

        return groups.stream()
                .flatMap(g -> g.getCurrentPositions().stream())
                .collect(Collectors.toList());
    }

    /**
     * Метод фильтрации списка позиций, принадлежащих заданной группе.
     *
     * @param group        группа позиций
     * @param positions    полный список позиций
     * @return список позиций, принадлежащих группе
     */
    private List<TransshipmentActPositionDto> filterPositionsByGroup(PositionRemainsCalculationGroup group,
                                                                     List<TransshipmentActPositionDto> positions) {
        return positions.stream()
                .filter(p -> group.equals(new PositionRemainsCalculationGroup(p)))
                .collect(Collectors.toList());
    }

    private List<TransshipmentActDto> findLeftTransshipmentActs(
            List<TransshipmentActPositionDto> positionsWithCalculatedVolumes,
            List<TransshipmentActDto> acts) {

        Set<UUID> previousActsIds = positionsWithCalculatedVolumes.stream()
                .map(p -> p.getPreviousTransshipmentAct().getId())
                .collect(Collectors.toSet());

        return acts.stream()
                .filter(a -> !previousActsIds.contains(a.getId()))
                .collect(Collectors.toList());
    }

    private List<ShipmentDto> findLeftShipmentActs(List<TransshipmentActPositionDto> positionsWithCalculatedVolumes,
                                                   List<ShipmentDto> acts) {

        Set<UUID> shipmentIds = positionsWithCalculatedVolumes.stream()
                .map(p -> p.getShipment().getId())
                .collect(Collectors.toSet());

        return acts.stream()
                .filter(a -> !shipmentIds.contains(a.getId()))
                .collect(Collectors.toList());
    }

    private AmountDto copy(AmountDto source) {
        return AmountDto.builder()
                .value(source.getValue())
                .uom(source.getUom())
                .build();
    }
}
