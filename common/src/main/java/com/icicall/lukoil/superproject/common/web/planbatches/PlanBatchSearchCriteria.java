package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PlanBatchSearchCriteria {
    String number;
    CargoType cargoType;
}
