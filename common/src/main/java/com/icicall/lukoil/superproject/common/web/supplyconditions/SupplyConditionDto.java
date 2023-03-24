package com.icicall.lukoil.superproject.common.web.supplyconditions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SupplyConditionDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    boolean active;
}
