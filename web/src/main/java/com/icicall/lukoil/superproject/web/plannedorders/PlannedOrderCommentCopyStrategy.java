package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class PlannedOrderCommentCopyStrategy implements CopyStrategy<PlannedOrderCommentDto> {

    @Override
    @Mapping(target = "id", expression = GENERATE_ID)
    public abstract PlannedOrderCommentDto copy(PlannedOrderCommentDto source);
}
