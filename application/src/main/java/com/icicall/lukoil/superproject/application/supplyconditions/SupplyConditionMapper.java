package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import org.mapstruct.Mapper;

@Mapper
public abstract class SupplyConditionMapper {
    abstract SupplyConditionDto mapToDto(SupplyDirection entity);
}
