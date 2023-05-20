package com.icicall.lukoil.superproject.common.web.countries;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CountrySearchCriteria {
    String nameTemplate;
    String code;
}
