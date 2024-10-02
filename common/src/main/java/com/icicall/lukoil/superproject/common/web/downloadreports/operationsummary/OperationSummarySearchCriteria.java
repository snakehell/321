package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import lombok.Value;

import java.time.YearMonth;

@Value
public class OperationSummarySearchCriteria {
    YearMonth month;
    String username;
}
