package com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary;

import lombok.Value;

import java.time.YearMonth;

@Value
public class ExportSummarySearchCriteria {
    YearMonth month;
    String username;
}
