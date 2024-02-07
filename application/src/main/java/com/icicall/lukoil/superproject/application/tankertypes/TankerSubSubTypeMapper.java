package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubSubType;
import org.mapstruct.Mapper;

@Mapper
public abstract class TankerSubSubTypeMapper {
    abstract TankerSubSubTypeDto mapToDto(TankerSubSubType tankerSubType);

    abstract TankerSubSubType mapToEntity(TankerSubSubTypeDto tankerSubTypeDto);
}
