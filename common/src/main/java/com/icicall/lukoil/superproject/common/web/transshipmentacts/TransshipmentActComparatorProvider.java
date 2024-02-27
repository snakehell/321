package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.experimental.UtilityClass;

import java.util.Comparator;

@UtilityClass
public class TransshipmentActComparatorProvider {
    public Comparator<TransshipmentActDto> getActDateNumberComparator() {
        return Comparator.comparing(TransshipmentActDto::getDate)
                .thenComparing(TransshipmentActDto::getNumber);
    }
}
