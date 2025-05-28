package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class PlannedOrderItemCopyStrategy implements CopyStrategy<PlannedOrderItemDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cellState", ignore = true)
    public abstract PlannedOrderItemDto copy(PlannedOrderItemDto source);
}
