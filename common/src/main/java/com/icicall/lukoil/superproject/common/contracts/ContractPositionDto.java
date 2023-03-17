package com.icicall.lukoil.superproject.common.contracts;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractPositionDto {
    @EqualsAndHashCode.Include
    UUID id;
    int positionNumber;
    String material;
    BigDecimal quantity;
    String uom;
    List<IncotermsItemDto> incotermsItems;
    boolean deleted;
}
