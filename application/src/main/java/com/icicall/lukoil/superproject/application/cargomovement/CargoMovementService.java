package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.CustomCargoDeclarationRow;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.PositionRemainsCalculationGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionGroup;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionsResultDto;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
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
    ShipmentService shipmentService;
    TransshipmentActService transshipmentActService;
    UomService uomService;

    public CargoMovementPrintedForm getPrintedForms(@NotNull CargoMovementSearchCriteria searchCriteria) {
        return cargoMovementPrintedFormQuery.perform(searchCriteria);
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

    public TransshipmentActPositionsResultDto buildPositions(@NotEmpty List<CargoMovementReportDto> dtos,
                                                             TankerloadPositionDto tankerloadPositionDto,
                                                             TransshipmentActTypeDto actType,
                                                             List<CustomCargoDeclarationRow> ccdRows,
                                                             ShipmentConditionDto shipmentCondition,
                                                             boolean transshipmentFromShipment) {
        ReportDataType dataType = dtos.get(0).getDataType();
        Collection<UUID> ids = dtos.stream()
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());

        if (dataType == ReportDataType.SHIPMENT) {
            var result = buildActPositionsFromShipments(ids, transshipmentFromShipment);
            result.setPositions(positionsUnification(result));
            return result;
        }

        if (dataType == ReportDataType.TRANSSHIPMENT || dataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            var result = buildActPositionsFromActs(ids, tankerloadPositionDto, actType, ccdRows, shipmentCondition);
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

    private TransshipmentActPositionsResultDto buildActPositionsFromShipments(Collection<UUID> ids,
                                                                              boolean transshipmentFromShipment) {
        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
        val shipmentsRelatedPositions =
                shipmentService.getNextActsPositions(ids, transshipmentFromShipment);
        ShipmentSearchCriteria searchCriteria = ShipmentSearchCriteria.builder()
                .ids(ids)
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
                .filter(p -> p.getAmount().getValue().compareTo(BigDecimal.ZERO) > 0)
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

    private TransshipmentActPositionsResultDto buildActPositionsFromActs(Collection<UUID> ids,
                                                                         TankerloadPositionDto tankerloadPositionDto,
                                                                         TransshipmentActTypeDto actType,
                                                                         List<CustomCargoDeclarationRow> ccdRows,
                                                                         ShipmentConditionDto shipmentCondition) {
        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(ids)
                .build();
        List<TransshipmentActDto> acts = transshipmentActService.getActs(searchCriteria);

        return actType.getActionType().equals(ActionType.DISPATCH)
                ? buildPositionsWithVolumes(acts, tankerloadPositionDto, actType, ccdRows, shipmentCondition)
                : new TransshipmentActPositionsResultDto(
                        buildPositionsWithInitialVolumes(acts, tankerloadPositionDto, actType, shipmentCondition));
    }

    private TransshipmentActPositionsResultDto buildPositionsWithVolumes(List<TransshipmentActDto> acts,
                                                                         TankerloadPositionDto tankerloadPosition,
                                                                         TransshipmentActTypeDto actType,
                                                                         List<CustomCargoDeclarationRow> ccdRows,
                                                                         ShipmentConditionDto shipmentCondition) {
        if (isSelectedByFifo(ccdRows)) {
            List<TransshipmentActPositionDto> positionsByFifo = new ArrayList<>();

            for (CustomCargoDeclarationRow row : ccdRows) {
                var positions =
                        buildNextActPositions(tankerloadPosition, actType, shipmentCondition, row.getPositions());
                BigDecimal totalMass = row.getSelectedMass();

                if (totalMass != null) {
                    BigDecimal positionsTotalAmountByFifo = BigDecimal.ZERO;

                    for (TransshipmentActPositionDto position : positions) {
                        BigDecimal nextIterationTotal = positionsTotalAmountByFifo.add(position.getAmount().getValue());

                        if (nextIterationTotal.compareTo(totalMass) >= 0) {
                            position.setAmount(AmountDto.builder()
                                    .value(totalMass.subtract(positionsTotalAmountByFifo))
                                    .uom(position.getAmount().getUom())
                                    .build());
                            positionsByFifo.add(position);
                            break;
                        } else {
                            positionsTotalAmountByFifo = nextIterationTotal;
                            positionsByFifo.add(position);
                        }
                    }
                }
            }
            return new TransshipmentActPositionsResultDto(positionsByFifo);
        }

        var positions = buildPositionsWithInitialVolumes(acts, tankerloadPosition, actType, shipmentCondition);

        var actsIds = acts.stream()
                .map(TransshipmentActDto::getId)
                .collect(Collectors.toSet());

        positions = calculatePositionsVolumes(actsIds, positions);
        List<TransshipmentActDto> leftActs = findLeftTransshipmentActs(positions, acts);

        return TransshipmentActPositionsResultDto.ofTransshipment(positions, leftActs);
    }

    private boolean isSelectedByFifo(List<CustomCargoDeclarationRow> ccdRows) {
        return ccdRows.stream()
                .map(CustomCargoDeclarationRow::getSelectedMass)
                .anyMatch(Objects::nonNull);
    }

    /**
     * Метод создает позиции акта для типа груза Нефтепродукты.
     * Используется в попапе создания акта.
     *
     * @param acts                      Список актов, на основе которых создается новый ПД
     * @param tankerloadPosition        Позиция номинации
     * @param actType                   Тип создаваемого акта
     * @param shipmentCondition         Условие отгрузки создаваемого акта
     * @return список созданных позиций нового акта
     */
    private List<TransshipmentActPositionDto> buildPositionsWithInitialVolumes(
            List<TransshipmentActDto> acts,
            TankerloadPositionDto tankerloadPosition,
            TransshipmentActTypeDto actType,
            ShipmentConditionDto shipmentCondition) {

        return acts.stream()
                .flatMap(act -> act.getPositions().stream()
                        .filter(position -> !position.isDeleted())
                        .map(position -> buildNextActPosition(
                                tankerloadPosition,
                                actType,
                                shipmentCondition,
                                position,
                                act)))
                .collect(Collectors.toList());
    }

    private List<TransshipmentActPositionDto> buildNextActPositions(
            TankerloadPositionDto tankerloadPosition,
            TransshipmentActTypeDto actType,
            ShipmentConditionDto shipmentCondition,
            List<TransshipmentActPositionDto> positions) {

        return positions.stream()
                .map(position -> buildNextActPosition(
                        tankerloadPosition,
                        actType,
                        shipmentCondition,
                        position,
                        position.getTransshipmentAct()))
                .collect(Collectors.toList());
    }

    private TransshipmentActPositionDto buildNextActPosition(TankerloadPositionDto tankerloadPosition,
                                                             TransshipmentActTypeDto actType,
                                                             ShipmentConditionDto shipmentCondition,
                                                             TransshipmentActPositionDto position,
                                                             TransshipmentActDto previousAct) {
        return TransshipmentActPositionDto.builder()
                .id(UUID.randomUUID())
                .previousTransshipmentAct(previousAct)
                .shipment(position.getShipment())
                .planBatch(!shipmentCondition.isPipe() && actType.getActionType() == ActionType.DISPATCH
                        ? null
                        : position.getPlanBatch())
                .inventorySurplus(position.getInventorySurplus())
                .inventoryPositionSurplus(position.getInventoryPositionSurplus())
                .tankerloadPosition(tankerloadPosition)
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
     * @param positions    список первоначальных позиций с нерассчитанным остатком
     * @return список позиций с рассчитанным остатком
     */
    public List<TransshipmentActPositionDto> calculatePositionsVolumes(Set<UUID> actsIds,
                                                                        List<TransshipmentActPositionDto> positions) {
        // Формируем группы позиций, принадлежащих одному акту,
        // у которых совпадают первичная отгрузка и излишек.
        var groups = positions.stream()
                .map(PositionRemainsCalculationGroup::new)
                .collect(Collectors.toSet());

        var nextActsPositions = transshipmentActService.getNextActsPositions(actsIds);

        groups.forEach(group -> {
            // Получаем список текущих позиций, принадлежащих группе
            group.getCurrentPositions()
                    .addAll(filterPositionsByGroup(group, positions));

            // Получаем список позиций "следующего" плеча, принадлежащих группе
            group.getNextPositions()
                    .addAll(filterPositionsByGroup(group, nextActsPositions));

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

                        // Убираем из рассмотрения полносью отгруженные позиции
                        group.getCurrentPositions()
                                .removeAll(shippedPositions);
                    });
        });

        return groups.stream()
                .flatMap(g -> g.getCurrentPositions().stream())
                .collect(Collectors.toList());
    }

    /**
     * Метод фильтрации списка позиций, принадлежаших заданной группе.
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

    public Set<ShipmentDto> checkIfShipmentsWereReceived(Set<UUID> actIds) {
        return shipmentService.checkIfShipmentsWereReceived(actIds);
    }
}
