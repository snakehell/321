package com.icicall.lukoil.superproject.common.web.uoms;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UomSearchCriteria {
    String nameTemplate;
    String code;
}
