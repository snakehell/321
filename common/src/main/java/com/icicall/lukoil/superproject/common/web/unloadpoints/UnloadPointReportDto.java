package com.icicall.lukoil.superproject.common.web.unloadpoints;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class UnloadPointReportDto {
    @EqualsAndHashCode.Include
    UUID id;
    String destination;
    boolean active;
    boolean canBeDeleted;
}
