package com.icicall.lukoil.superproject.common.web.counterparties;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CounterpartySearchCriteria {
    String nameTemplate;
    String code;
}
