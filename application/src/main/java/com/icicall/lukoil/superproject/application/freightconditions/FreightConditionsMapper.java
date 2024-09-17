package com.icicall.lukoil.superproject.application.freightconditions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.domain.main.freightconditions.FreightCondition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class FreightConditionsMapper extends AbstractEntityMapper<FreightCondition, FreightConditionDto, UUID>
        implements DtoMapper<FreightCondition, FreightConditionDto> {

    @Override
    protected FreightCondition newInstance() {
        return new FreightCondition();
    }
}
