package com.icicall.lukoil.superproject.common.web.cargoacceptance;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CargoAcceptanceTypeSearchCriteria {
    String nameTemplate;
    boolean onlyActive;
}
