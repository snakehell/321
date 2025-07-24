package com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata;

import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class FullRegisterShipmentsDataSearchCriteria {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    UUID salesPlaceId;
    UUID oilTypeId;
    List<UUID> producerIds;
    List<Integer> tankerIds;
    List<String> routeTelegramNumbers;
    String username;
}
