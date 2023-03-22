package com.icicall.lukoil.superproject.common.web.supplydirections;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupplyDirectionSearchCriteria {
    String nameTemplate;
    String code;
}
