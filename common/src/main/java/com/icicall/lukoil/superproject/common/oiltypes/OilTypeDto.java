package com.icicall.lukoil.superproject.common.oiltypes;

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
public class OilTypeDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
}
