package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto.RouteDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {RouteSectionMapper.class})
public abstract class RouteMapper
        extends AbstractEntityMapper<Route, RouteDto, UUID>
        implements DtoMapper<Route, RouteDto> {

    @AfterMapping
    protected RouteDto bind(@MappingTarget RouteDtoBuilder builder) {
        RouteDto dto = builder.build();

        dto.getRouteSections()
                .forEach(rs -> rs.setRoute(dto));

        return dto;
    }

    @AfterMapping
    protected Route bind(@MappingTarget Route route) {
        route.getRouteSections()
                .forEach(rs -> rs.setRoute(route));

        return route;
    }

    @Override
    protected Route newInstance() {
        return new Route();
    }
}
