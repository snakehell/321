package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = RouteSectionMapper.class)
public abstract class RouteMapper
        extends AbstractEntityMapper<Route, RouteDto, UUID>
        implements DtoMapper<Route, RouteDto> {

    @Override
    @FullMapping
    @Mapping(target = "routeSections", qualifiedBy = FullMapping.class)
    public abstract Route mapToEntity(RouteDto dto);
}
