package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.SettingSalesPlace;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {SalesPlacesMapper.class, ProducerRouteNodeMapper.class})
public abstract class SettingSalesPlaceMapper
        extends AbstractEntityMapper<SettingSalesPlace, SettingSalesPlaceDto, UUID>
        implements DtoMapper<SettingSalesPlace, SettingSalesPlaceDto> {

    @Override
    @FullMapping
    @Mapping(target = "producerRouteNode", qualifiedBy = FullMapping.class)
    public abstract SettingSalesPlace mapToEntity(SettingSalesPlaceDto dto);
}
