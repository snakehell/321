package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class TankerNameMapper
        extends AbstractEntityMapper<TankerName, TankerNameDto, UUID>
        implements DtoMapper<TankerName, TankerNameDto> {

    protected TankerName newInstance() {
        return new TankerName();
    }
}
