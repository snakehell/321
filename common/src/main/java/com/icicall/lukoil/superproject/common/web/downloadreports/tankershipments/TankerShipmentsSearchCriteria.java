package com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments;

import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class TankerShipmentsSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    UUID terminalId;
    Collection<UUID> refineryIds;
    String username;
}
