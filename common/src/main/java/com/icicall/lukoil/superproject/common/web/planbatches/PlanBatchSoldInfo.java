package com.icicall.lukoil.superproject.common.web.planbatches;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PlanBatchSoldInfo {

    BigDecimal soldGross = BigDecimal.ZERO;

    BigDecimal soldNet = BigDecimal.ZERO;

    BigDecimal soldGost = BigDecimal.ZERO;
}
