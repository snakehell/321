package com.icicall.lukoil.superproject.common.web.tariffsections;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TariffSectionSearchCriteria {
    String tariffSectionName;
    String code;
    String serviceProviderName;
    Boolean active;
    CargoType cargoType;
    List<UUID> excludedTariffSections;
    LocalDate tariffsFilterDate;
}
