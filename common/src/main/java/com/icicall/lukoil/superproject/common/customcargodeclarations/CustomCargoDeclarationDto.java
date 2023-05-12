package com.icicall.lukoil.superproject.common.customcargodeclarations;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    String contractNumber;
    String countryCode;
    String recipient;
    String customer;
    String supplyCondition;
    String supplyDirection;
    String externalNumber;
    List<CustomCargoDeclarationPositionDto> positions;
}
