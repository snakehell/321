package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class SettingSalesPlaceCopyStrategy implements CopyStrategy<SettingSalesPlaceDto> {

    // TODO: при реализации нефтепродуктов учесть заполнение producerRouteNode
    @Override
    @Mapping(target = "id", ignore = true)
    public abstract SettingSalesPlaceDto copy(SettingSalesPlaceDto source);
}
