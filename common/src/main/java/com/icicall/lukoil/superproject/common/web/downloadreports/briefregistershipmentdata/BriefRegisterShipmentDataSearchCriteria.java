package com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata;

import lombok.Value;

import java.time.YearMonth;

@Value
public class BriefRegisterShipmentDataSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    String username;
}
