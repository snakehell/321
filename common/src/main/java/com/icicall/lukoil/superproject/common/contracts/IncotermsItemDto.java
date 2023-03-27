package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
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
    SupplyConditionDto supplyCondition;
    SupplyDirectionDto supplyDirection;
    SupplyDirectionDto supplyDirectionAddition;
}
