package com.icicall.lukoil.superproject.common.web.tariffs;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TariffReportDto implements Serializable {
    UUID tariffId;
    UUID tariffSectionId;
    String name;
    String code;
    UUID serviceProviderId;
    String serviceProviderName;
    UUID serviceTypeId;
    String serviceTypeName;
    LocalDate startDate;
    CargoType cargoType;
    BigDecimal price;
    String currency;
    Unit unit;
    boolean active;
    boolean manually;
}
