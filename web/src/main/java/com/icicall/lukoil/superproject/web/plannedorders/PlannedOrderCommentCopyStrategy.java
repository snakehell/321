package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import static com.icicall.lukoil.superproject.common.utils.MapperUtils.MethodReferences.GENERATE_ID;

@Mapper
public abstract class PlannedOrderCommentCopyStrategy implements CopyStrategy<PlannedOrderCommentDto> {

    @CopyAsNew
    @Mapping(target = "id", expression = GENERATE_ID)
    public abstract PlannedOrderCommentDto copyAsNew(PlannedOrderCommentDto source);
}
