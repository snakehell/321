package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IncotermsItemDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String version;
    SupplyConditionDto supplyCondition;
    SupplyDirectionDto supplyDirection;
    SupplyDirectionDto supplyDirectionAddition;
}
