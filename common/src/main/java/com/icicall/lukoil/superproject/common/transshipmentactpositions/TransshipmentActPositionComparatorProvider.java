package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.util.Comparator;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;

@UtilityClass
public class TransshipmentActPositionComparatorProvider {
    public Comparator<TransshipmentActPositionDto> getPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getPreviousTransshipmentAct().getDate())
                    .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getShipmentDate),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getWaybillNumber),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getVehicleNumber),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> extractField(p.getInventoryPositionSurplus(), InventoryPositionDto::getNumber),
                            nullsLast(naturalOrder()));
    }

    public Comparator<TransshipmentActPositionDto> getHeadActPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getTransshipmentAct().getDate())
                    .thenComparing(p -> p.getTransshipmentAct().getNumber())
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getShipmentDate),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getWaybillNumber),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getVehicleNumber),
                            nullsLast(naturalOrder()));
    }

    public Comparator<TransshipmentActPositionDto> getTailActPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getPreviousTransshipmentAct().getDate())
                    .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getShipmentDate),
                            nullsFirst(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getWaybillNumber),
                            nullsFirst(naturalOrder()))
                    .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getVehicleNumber),
                            nullsFirst(naturalOrder()))
                    .thenComparing(p -> p.getAmount().getValue());
    }
}
