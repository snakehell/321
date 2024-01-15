package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.Value;

import java.math.BigDecimal;

@Value
public class TransshipmentActValidatorHolder {
    TransshipmentActDto transshipmentAct;
    AmountDto amount;

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        this.amount = transshipmentAct.getAmount();
    }

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct,
                                           BigDecimal volumeTonFromEditor,
                                           UomDto volumeTonUomFromEditor) {
        this.transshipmentAct = transshipmentAct;
        this.amount = AmountDto.builder()
                .value(volumeTonFromEditor)
                .uom(volumeTonUomFromEditor)
                .build();
    }
}
