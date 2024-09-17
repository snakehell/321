package com.icicall.lukoil.superproject.common.web.freightconditions;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FreightConditionsSearchCriteria {
    String nameTemplate;
    boolean showOnlyActive;
}
