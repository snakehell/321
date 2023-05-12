package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import org.mapstruct.Mapper;

@Mapper
public abstract class SupplyConditionMapper implements DtoMapper<SupplyCondition, SupplyConditionDto> {
}
