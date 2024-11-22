package com.icicall.lukoil.superproject.application.routenodes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class RouteNodeMapper
        extends AbstractEntityMapper<RouteNode, RouteNodeDto, UUID>
        implements DtoMapper<RouteNode, RouteNodeDto> {
    @Override
    protected RouteNode newInstance() {
        return new RouteNode();
    }
}
