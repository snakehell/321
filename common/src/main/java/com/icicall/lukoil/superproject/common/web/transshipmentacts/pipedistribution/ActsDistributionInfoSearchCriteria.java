package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;

@Value
@Builder
public class ActsDistributionInfoSearchCriteria {
    List<String> routeTelegrams;
    YearMonth shippingPeriod;
    Collection<Integer> planBatchIds;
}
