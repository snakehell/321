package com.icicall.lukoil.superproject.web.riverloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class RiverloadCommentCopyStrategy implements CopyStrategy<TankerloadCommentDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    public abstract TankerloadCommentDto copy(TankerloadCommentDto comment);
}
