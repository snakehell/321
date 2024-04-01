package com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation;

import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;

@Value
@Builder
public class PortShipmentsInformationSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
}
