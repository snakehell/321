package com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement;

import lombok.Value;

import java.time.YearMonth;
import java.util.UUID;

@Value
public class ContractEnforcementSearchCriteria {
    YearMonth period;
    String username;
    UUID respondentId;
}
