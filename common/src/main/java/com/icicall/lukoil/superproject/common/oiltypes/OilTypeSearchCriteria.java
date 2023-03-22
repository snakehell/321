package com.icicall.lukoil.superproject.common.oiltypes;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OilTypeSearchCriteria {
    String nameTemplate;
    String code;
}
