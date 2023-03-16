package com.icicall.lukoil.superproject.common.oiltypes;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OilTypeDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
}
