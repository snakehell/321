package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import org.mapstruct.Mapper;

@Mapper(uses = {TankerSubTypeMapper.class, TankerSubSubTypeMapper.class})
public abstract class TankerTypeMapper {
    abstract TankerTypeDto mapToDto(TankerType tankerType);

    abstract TankerType mapToEntity(TankerTypeDto tankerTypeDto);
}
