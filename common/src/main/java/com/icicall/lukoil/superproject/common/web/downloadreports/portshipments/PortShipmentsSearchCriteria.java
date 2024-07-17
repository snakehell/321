package com.icicall.lukoil.superproject.common.web.downloadreports.portshipments;

import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;

@Value
@Builder
public class PortShipmentsSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    String username;
}
