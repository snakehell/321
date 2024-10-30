package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import lombok.Value;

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
        return TransshipmentActPositionComparatorProvider.getPositionComparator()
                .compare(this.position, o.position);
    }
}
