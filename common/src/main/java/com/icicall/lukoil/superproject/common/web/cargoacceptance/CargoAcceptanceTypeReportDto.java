package com.icicall.lukoil.superproject.common.web.cargoacceptance;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoAcceptanceTypeReportDto {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean active;
    boolean canBeDeleted;
}
