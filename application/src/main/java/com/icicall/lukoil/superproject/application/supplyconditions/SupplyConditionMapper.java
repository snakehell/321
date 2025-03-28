package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class SupplyConditionMapper extends AbstractEntityMapper<SupplyCondition, SupplyConditionDto, UUID>
        implements DtoMapper<SupplyCondition, SupplyConditionDto> {
}
