package com.icicall.lukoil.superproject.common.contracts;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IncotermsItemDto {
    @EqualsAndHashCode.Include
    UUID id;
    String version;
    String supplyCondition;
    String supplyDirection;
    String supplyDirectionAddition;
}
