package com.icicall.lukoil.superproject.application.supplychains;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionBuildingParameters;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionGroup;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyChainsService {

    UomService uomService;
    ShipmentService shipmentService;
    InventoryService inventoryService;
    TransshipmentActService transshipmentActService;
    SupplyChainsReportQuery supplyChainsReportQuery;

    public List<SupplyChainReportDto> getReports(@NotNull SupplyChainsSearchCriteria searchCriteria) {
        return supplyChainsReportQuery.perform(searchCriteria);
    }

    public List<TransshipmentActPositionDto> buildPositions(
            @NonNull TransshipmentActPositionBuildingParameters parameters) {

        if (CollectionUtils.isEmpty(parameters.getItems())) {
            throw new IllegalArgumentException("Items list can not be null or empty");
        }

        List<TransshipmentActPositionDto> positions = Stream.of(
                buildShipmentPositions(parameters),
                buildSurplusPositions(parameters),
                buildActPositions(parameters))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        return positionsUnification(positions);
    }

    private Map<UUID, BigDecimal> getRemainsMap(List<SupplyChainReportDto> items,
                                                Function<SupplyChainReportDto, UUID> function) {
        return items.stream()
                .collect(Collectors.toMap(
                        function,
                        p -> Optional.ofNullable(p.getRemains()).orElse(p.getVolume()))
                );
    }

    private List<TransshipmentActPositionDto> buildShipmentPositions(
            TransshipmentActPositionBuildingParameters parameters) {

        List<SupplyChainReportDto> filteredItems = getFiltered(parameters, SupplyChainReportDto::isShipment);

        if (CollectionUtils.isEmpty(filteredItems)) {
            return Collections.emptyList();
        }

        Map<UUID, BigDecimal> remainsMap = getRemainsMap(filteredItems, SupplyChainReportDto::getChainGroupId);

        ShipmentSearchCriteria searchCriteria = ShipmentSearchCriteria.builder()
                .ids(remainsMap.keySet())
                .build();

        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);

        return shipmentService.getAll(searchCriteria)
                .stream()
                .map(shipment -> TransshipmentActPositionDto.builder()
                        .shipment(shipment)
                        .customsCargoDeclaration(shipment.getCcd())
                        .amount(buildAmount(uom, remainsMap.get(shipment.getId())))
                        .build())
                .collect(Collectors.toList());
    }

    private List<TransshipmentActPositionDto> buildSurplusPositions(
            TransshipmentActPositionBuildingParameters parameters) {

        List<SupplyChainReportDto> filteredItems = getFiltered(parameters, SupplyChainReportDto::isSurplus);

        if (CollectionUtils.isEmpty(filteredItems)) {
            return Collections.emptyList();
        }

        Map<UUID, BigDecimal> remainsMap = getRemainsMap(filteredItems, SupplyChainReportDto::getChainGroupId);

        InventorySearchCriteria searchCriteria = InventorySearchCriteria.builder()
                .positionIds(remainsMap.keySet())
                .build();

        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);

        return inventoryService.getInventories(searchCriteria)
                .stream()
                .flatMap(inventory -> inventory.getPositions()
                        .stream()
                        .filter(p -> remainsMap.containsKey(p.getId()))
                        .map(p -> TransshipmentActPositionDto.builder()
                                .inventorySurplus(inventory)
                                .inventoryPositionSurplus(p)
                                .amount(buildAmount(uom, remainsMap.get(p.getId())))
                                .build()))
                .collect(Collectors.toList());
    }

    private List<TransshipmentActPositionDto> buildActPositions(
            TransshipmentActPositionBuildingParameters parameters) {

        List<SupplyChainReportDto> filteredItems = getFiltered(parameters, SupplyChainReportDto::isActPosition);

        if (CollectionUtils.isEmpty(filteredItems)) {
            return Collections.emptyList();
        }

        Map<UUID, BigDecimal> remainsMap = getRemainsMap(filteredItems, SupplyChainReportDto::getPositionId);

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .positionIds(remainsMap.keySet())
                .onlyActive(true)
                .build();

        return transshipmentActService.getActs(searchCriteria)
                .stream()
                .flatMap(act -> act.getPositions()
                        .stream()
                        .filter(position -> remainsMap.containsKey(position.getId()))
                        .map(position -> TransshipmentActPositionDto.builder()
                                .previousTransshipmentAct(act)
                                .planBatch(!parameters.getShipmentCondition().isPipe()
                                        && parameters.getActType().getActionType() == ActionType.DISPATCH
                                            ? null
                                            : position.getPlanBatch())
                                .shipment(position.getShipment())
                                .inventorySurplus(position.getInventorySurplus())
                                .inventoryPositionSurplus(position.getInventoryPositionSurplus())
                                .customsCargoDeclaration(position.getCustomsCargoDeclaration())
                                .amount(buildAmount(position.getAmount().getUom(), remainsMap.get(position.getId())))
                                .additionalAmounts(position.getAdditionalAmounts()
                                        .stream()
                                        .map(this::copy)
                                        .collect(Collectors.toCollection(ArrayList::new)))
                                .build())
                )
                .collect(Collectors.toList());
    }


    private List<SupplyChainReportDto> getFiltered(TransshipmentActPositionBuildingParameters parameters,
                                                   Predicate<SupplyChainReportDto> predicate) {
        return parameters.getItems()
                .stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    private AmountDto buildAmount(UomDto uom, BigDecimal value) {
        return AmountDto.builder()
                .uom(uom)
                .value(value)
                .build();
    }

    private AmountDto copy(AmountDto source) {
        return AmountDto.builder()
                .value(source.getValue())
                .uom(source.getUom())
                .build();
    }

    private List<TransshipmentActPositionDto> positionsUnification(List<TransshipmentActPositionDto> positions) {
        return new ArrayList<>(positions.stream()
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
}
