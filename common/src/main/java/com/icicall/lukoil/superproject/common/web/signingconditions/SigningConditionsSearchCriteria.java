package com.icicall.lukoil.superproject.common.web.signingconditions;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SigningConditionsSearchCriteria {
    String nameTemplate;
    boolean showOnlyActive;
}
