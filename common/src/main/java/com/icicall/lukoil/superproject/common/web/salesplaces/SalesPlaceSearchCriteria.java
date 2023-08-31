package com.icicall.lukoil.superproject.common.web.salesplaces;

import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SalesPlaceSearchCriteria {
    String nameTemplate;
    String code;
    CountryDto country;
    String countryNameTemplate;
    Boolean active;
}
