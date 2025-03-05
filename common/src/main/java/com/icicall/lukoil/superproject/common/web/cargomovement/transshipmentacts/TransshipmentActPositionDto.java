package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActPositionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    @ToString.Exclude
    TransshipmentActDto transshipmentAct;
    @ToString.Exclude
    TransshipmentActDto previousTransshipmentAct;
    ShipmentDto shipment;
    String containerNumber;
    PlanBatchDto planBatch;
    TankerloadPositionDto tankerloadPosition;
    Boolean routeChangeIndicator;
    AmountDto amount;
    InventoryDto inventorySurplus;
    InventoryPositionDto inventoryPositionSurplus;
    String customsCargoDeclaration;
    @Builder.Default
    List<AmountDto> additionalAmounts = new ArrayList<>();
    /**
     * Поле используется при расчете остатка к распределению при связке актов по трубе Транснефть.
     */
    BigDecimal remains;
    /**
     * Поле используется при подборе объема позиций при их распределении по FIFO.
     */
    BigDecimal selectedMass;
    /**
     * Поле используется для указания ID базовой позиции при создании новых позиций на основании существующих.
     */
    UUID sourceId;
    boolean deleted;
    boolean primaryPosition;

    public String resolveProducer() {
        if (shipment != null) {
            return extractField(shipment.getRefinery(), CounterpartyDto::getName);
        }

        if (planBatch != null) {
            return extractField(planBatch.getProducer(), CounterpartyDto::getName);
        }

        if (inventoryPositionSurplus != null) {
            return extractField(inventoryPositionSurplus.getRefinery(), CounterpartyDto::getName);
        }

        return null;
    }

    /**
     * Метод проверяет, что транспортное средство отгрузки в позиции присутствует в списке.
     *
     * @param shipmentVehicleNumbers    Список ТС отгрузки.
     * @return {@code true}, если ТС отгрузки присутствует в списке, иначе {@code false}.
     */
    public boolean isMatchedByVehicleNumber(List<String> shipmentVehicleNumbers) {
        String vehicleNumber = Optional.ofNullable(shipment)
                .map(ShipmentDto::getVehicleNumber)
                .map(String::toLowerCase)
                .orElse("");

        return shipmentVehicleNumbers.contains(vehicleNumber);
    }
}
