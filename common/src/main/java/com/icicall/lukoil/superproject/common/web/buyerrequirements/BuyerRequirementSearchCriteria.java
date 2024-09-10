package com.icicall.lukoil.superproject.common.web.buyerrequirements;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BuyerRequirementSearchCriteria {
    String nameTemplate;
    String requirementTextTemplate;
    boolean onlyActive;
}
