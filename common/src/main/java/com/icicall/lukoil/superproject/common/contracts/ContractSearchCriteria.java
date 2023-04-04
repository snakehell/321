package com.icicall.lukoil.superproject.common.contracts;

import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class ContractSearchCriteria {
    String numberTemplate;
    UUID customerId;
    String customerNameTemplate;
    ContractType contractType;
}
