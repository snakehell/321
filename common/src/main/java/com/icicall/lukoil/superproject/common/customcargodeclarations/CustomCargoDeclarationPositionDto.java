package com.icicall.lukoil.superproject.common.customcargodeclarations;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationPositionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    Integer positionNumber;
    BigDecimal quantity;
    String uom;
    String statisticalItemNumber;
    String description;
    BigDecimal grossWeight;
    BigDecimal netWeight;
    String temporaryCustomDeclaration;
}
