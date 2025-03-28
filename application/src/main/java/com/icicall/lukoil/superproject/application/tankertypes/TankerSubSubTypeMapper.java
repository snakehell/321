package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubSubType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class TankerSubSubTypeMapper extends AbstractEntityMapper<TankerSubSubType, TankerSubSubTypeDto, UUID>
        implements DtoMapper<TankerSubSubType, TankerSubSubTypeDto> {
}
