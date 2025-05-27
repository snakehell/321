package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.ProducerRouteNode;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {CounterpartyMapper.class, RouteNodeMapper.class})
public abstract class ProducerRouteNodeMapper
        extends AbstractEntityMapper<ProducerRouteNode, ProducerRouteNodeDto, UUID>
        implements DtoMapper<ProducerRouteNode, ProducerRouteNodeDto> {
}
