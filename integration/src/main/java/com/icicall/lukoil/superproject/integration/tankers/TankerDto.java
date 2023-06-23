package com.icicall.lukoil.superproject.integration.tankers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TankerDto {
    String code;
    Boolean deleted;
    String imo;
    String nameRu;
    String nameEn;
    String owner;
    BigDecimal length;
    BigDecimal width;
    BigDecimal maxCapacity;
    BigDecimal maxDraught;
}
