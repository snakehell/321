package com.icicall.lukoil.superproject.common.customcargodeclarations;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationPositionDto {
    @EqualsAndHashCode.Include
    UUID id;
    Integer positionNumber;
    BigDecimal quantity;
    String uom;
    String statisticalItemNumber;
    String description;
}
