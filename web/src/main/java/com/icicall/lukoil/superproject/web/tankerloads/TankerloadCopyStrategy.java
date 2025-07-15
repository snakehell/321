package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class TankerloadCopyStrategy implements CopyStrategy<TankerloadDto> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    @Mapping(target = "tankerloadComments", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "readinessStatus", ignore = true)
    public abstract TankerloadDto copy(TankerloadDto source);
}
