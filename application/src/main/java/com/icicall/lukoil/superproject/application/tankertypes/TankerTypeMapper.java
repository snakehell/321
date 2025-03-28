package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {TankerSubTypeMapper.class, TankerSubSubTypeMapper.class})
public abstract class TankerTypeMapper extends AbstractEntityMapper<TankerType, TankerTypeDto, UUID>
        implements DtoMapper<TankerType, TankerTypeDto> {
}
