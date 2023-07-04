package com.icicall.lukoil.superproject.common.web.counterparties;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class CounterpartySearchCriteria {
    String nameTemplate;
    String code;
    List<Role> roles;
}
