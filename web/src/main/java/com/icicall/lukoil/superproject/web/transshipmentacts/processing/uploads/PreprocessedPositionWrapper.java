package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.Value;

import java.time.LocalDate;
import java.util.Comparator;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Обертка для позиции акта при создании/обновлении актов по FIFO с целью демаркации
 * подбираемых позиций на позиции акта приема/излишка.
 */
@Value
public class PreprocessedPositionWrapper implements Comparable<PreprocessedPositionWrapper> {

    /**
     * Позиция акта.
     */
    TransshipmentActPositionDto position;

    /**
     * Индикатор основания формирования.
     * <ul>
     *   <li><code>true</code> - На основании позиции излишка.</li>
     *   <li><code>false</code> - На основании позиции акта приема.</li>
     * </ul>
     */
    boolean basedOnSurplus;

    public PreprocessedPositionWrapper(TransshipmentActPositionDto position, boolean basedOnSurplus) {
        this.position = position;
        this.basedOnSurplus = basedOnSurplus;
    }

    public PreprocessedPositionWrapper(TransshipmentActPositionDto position) {
        this(position, false);
    }

    @Override
    public int compareTo(PreprocessedPositionWrapper o) {
        return getPositionFifoComparator()
                .compare(this.position, o.position);
    }

    private static Comparator<TransshipmentActPositionDto> getPositionFifoComparator() {
        return Comparator.<TransshipmentActPositionDto, LocalDate>comparing(
                p -> p.getPreviousTransshipmentAct().getDate())
                .thenComparing(p -> p.getPreviousTransshipmentAct().getNumber())
                .thenComparing(p -> extractField(p.getShipment(), ShipmentDto::getVehicleNumber),
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(p -> extractField(p.getInventoryPositionSurplus(),
                        InventoryPositionDto::getNumber), Comparator.nullsLast(Comparator.naturalOrder()));
    }
}
