package com.icicall.lukoil.superproject.application.singningconditions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.domain.main.signingconditions.SigningCondition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class SigningConditionsMapper
        extends AbstractEntityMapper<SigningCondition, SigningConditionDto, UUID>
        implements DtoMapper<SigningCondition, SigningConditionDto> {

    @Override
    protected SigningCondition newInstance() {
        return new SigningCondition();
    }
}
