package com.icicall.lukoil.superproject.web.riverloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.List;

@Mapper(uses = {RiverloadPositionCopyStrategy.class, RiverloadCommentCopyStrategy.class})
public abstract class RiverloadCopyStrategy implements CopyStrategy<TankerloadDto> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    public abstract TankerloadDto copy(TankerloadDto source);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<TankerloadPositionDto> copyPositions(List<TankerloadPositionDto> positions);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<TankerloadCommentDto> copyComments(List<TankerloadCommentDto> comments);
}
