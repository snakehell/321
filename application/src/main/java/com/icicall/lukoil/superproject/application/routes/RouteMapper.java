package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import org.mapstruct.Mapper;

@Mapper(uses = RouteSectionMapper.class)
public abstract class RouteMapper implements DtoMapper<Route, RouteDto> {
}
