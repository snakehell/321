package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import org.mapstruct.Mapper;

@Mapper
public abstract class RouteNodeMapper implements DtoMapper<RouteNode, RouteNodeDto> {
}
