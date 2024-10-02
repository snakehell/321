package com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches;

import lombok.Value;

import java.time.YearMonth;

@Value
public class LinkedPlanBatchesSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    String username;
}
