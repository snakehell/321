package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.routes.RouteSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import org.mapstruct.Mapper;

@Mapper
public abstract class RouteSectionMapper implements DtoMapper<RouteSection, RouteSectionDto> {
}
