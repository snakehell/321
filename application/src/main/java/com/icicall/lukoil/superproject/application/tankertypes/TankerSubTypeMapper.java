package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = TankerSubSubTypeMapper.class)
public abstract class TankerSubTypeMapper extends AbstractEntityMapper<TankerSubType, TankerSubTypeDto, UUID>
        implements DtoMapper<TankerSubType, TankerSubTypeDto> {
}
