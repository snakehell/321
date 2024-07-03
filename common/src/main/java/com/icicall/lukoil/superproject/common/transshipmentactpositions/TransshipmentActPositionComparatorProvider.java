package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.util.Comparator;

import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;

@UtilityClass
public class TransshipmentActPositionComparatorProvider {
    public Comparator<TransshipmentActPositionDto> getPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getPreviousTransshipmentAct().getDate())
                    .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                    .thenComparing(p -> ObjectUtils.extractField(p.getShipment(), ShipmentDto::getVehicleNumber),
                            nullsLast(naturalOrder()))
                    .thenComparing(p -> ObjectUtils.extractField(p.getInventoryPositionSurplus(),
                            InventoryPositionDto::getNumber), nullsLast(naturalOrder()));
    }

    public Comparator<TransshipmentActPositionDto> getHeadActPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getTransshipmentAct().getDate())
                    .thenComparing(p -> p.getTransshipmentAct().getNumber())
                    .thenComparing(p -> p.getShipment() != null
                            ? p.getShipment().getShipmentDate()
                            : null, nullsLast(naturalOrder()))
                    .thenComparing(p -> p.getShipment() != null
                            ? p.getShipment().getWaybillNumber()
                            : null, nullsLast(naturalOrder()));
    }

    public Comparator<TransshipmentActPositionDto> getTailActPositionComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getPreviousTransshipmentAct().getDate())
                    .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                    .thenComparing(p -> p.getShipment() != null
                            ? p.getShipment().getShipmentDate()
                            : null, nullsFirst(naturalOrder()))
                    .thenComparing(p -> p.getShipment() != null
                            ? p.getShipment().getWaybillNumber()
                            : null, nullsFirst(naturalOrder()))
                    .thenComparing(p -> p.getAmount().getValue());
    }
}
