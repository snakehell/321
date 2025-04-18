package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper
public abstract class RouteNodeMapper
        extends AbstractEntityMapper<RouteNode, RouteNodeDto, UUID>
        implements DtoMapper<RouteNode, RouteNodeDto> {

    @Override
    @FullMapping
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "siknNumber")
    @Mapping(target = "cargoType")
    public abstract RouteNode mapToEntity(RouteNodeDto dto);
}
