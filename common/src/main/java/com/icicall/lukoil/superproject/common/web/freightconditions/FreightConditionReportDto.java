package com.icicall.lukoil.superproject.common.web.freightconditions;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FreightConditionReportDto {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean active;
    boolean canBeDeleted;
}
