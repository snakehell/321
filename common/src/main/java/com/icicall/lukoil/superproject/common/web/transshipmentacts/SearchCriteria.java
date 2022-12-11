package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SearchCriteria {
    String template;
    Operation operation;
}
