package com.icicall.lukoil.superproject.common.web.tariffsections;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TariffSectionChooserSearchCriteria {
    String tariffSectionName;
    String code;
    String serviceProviderName;
    Boolean active;
    CargoType cargoType;
}
