package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class LinkedCustomCargoDeclarationDto {
    String externalNumber;
    BigDecimal mass;
    String uomName;
}
