package com.icicall.lukoil.superproject.common.web.supplyconditions;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupplyConditionSearchCriteria {
    String nameTemplate;
    String code;
}
