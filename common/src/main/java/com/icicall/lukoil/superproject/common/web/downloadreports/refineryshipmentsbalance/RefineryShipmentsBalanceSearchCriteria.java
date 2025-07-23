package com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class RefineryShipmentsBalanceSearchCriteria {
    LocalDate sinceDate;
    LocalDate tillDate;
    LocalDate balanceDate;
    UUID transshipmentPointId;
    Collection<UUID> refineryIds;
    String username;
}
