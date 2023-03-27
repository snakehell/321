package com.icicall.lukoil.superproject.common.web.amounts;

import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;

@Value
@Builder
public class AmountDto implements Serializable {
    BigDecimal value;
    UomDto uom;
}
