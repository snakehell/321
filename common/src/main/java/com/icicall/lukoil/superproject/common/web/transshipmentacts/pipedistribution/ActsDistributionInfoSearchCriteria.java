package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.Value;

import java.time.YearMonth;
import java.util.List;

@Value
public class ActsDistributionInfoSearchCriteria {
    List<String> routeTelegrams;
    YearMonth shippingPeriod;
}
