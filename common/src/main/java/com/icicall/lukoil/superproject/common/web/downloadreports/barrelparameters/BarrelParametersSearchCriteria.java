package com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters;

import lombok.Value;

import java.time.YearMonth;

@Value
public class BarrelParametersSearchCriteria {
    String username;
    YearMonth sincePeriod;
    YearMonth tillPeriod;
}
