package com.icicall.lukoil.superproject.common.web.signingconditions;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SigningConditionReportDto {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean active;
    boolean canBeDeleted;
}
