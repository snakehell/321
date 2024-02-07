package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubType;
import org.mapstruct.Mapper;

@Mapper(uses = TankerSubSubTypeMapper.class)
public abstract class TankerSubTypeMapper {
    abstract TankerSubTypeDto mapToDto(TankerSubType tankerSubType);

    abstract TankerSubType mapToEntity(TankerSubTypeDto tankerSubTypeDto);
}
