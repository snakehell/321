package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SearchCriteria {
    String template;
    Operation operation;
}
