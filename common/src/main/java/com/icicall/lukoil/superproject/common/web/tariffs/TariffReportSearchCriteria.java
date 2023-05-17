package com.icicall.lukoil.superproject.common.web.tariffs;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class TariffReportSearchCriteria {
    String username;
    CargoType cargoType;
    LocalDate sinceDate;
    LocalDate tillDate;
    String tariffSectionTemplate;
    CounterpartyDto serviceProvider;
    Boolean active;
}
