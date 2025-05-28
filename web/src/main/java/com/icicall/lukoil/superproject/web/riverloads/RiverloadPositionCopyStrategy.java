package com.icicall.lukoil.superproject.web.riverloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class RiverloadPositionCopyStrategy implements CopyStrategy<TankerloadPositionDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "copyOrNew", constant = "true")
    public abstract TankerloadPositionDto copy(TankerloadPositionDto position);
}
