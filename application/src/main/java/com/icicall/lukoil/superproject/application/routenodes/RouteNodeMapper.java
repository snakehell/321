package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import org.mapstruct.Mapper;

@Mapper
public abstract class RouteNodeMapper {
    abstract RouteNodeDto mapToDto(RouteNode entity);
}
