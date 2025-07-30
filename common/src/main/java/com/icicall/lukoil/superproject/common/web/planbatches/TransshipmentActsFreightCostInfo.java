package com.icicall.lukoil.superproject.common.web.planbatches;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class TransshipmentActsFreightCostInfo {
    BigDecimal receiptVolumeValues;
    Boolean draftActsExist;
    String routeTelegramNumber;
    BigDecimal routeTelegramQuantityOut;
}
