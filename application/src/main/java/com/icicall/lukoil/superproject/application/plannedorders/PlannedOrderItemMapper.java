package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderItem;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        SalesPlacesMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class})
public abstract class PlannedOrderItemMapper extends AbstractEntityMapper<PlannedOrderItem, PlannedOrderItemDto, UUID>
        implements DtoMapper<PlannedOrderItem, PlannedOrderItemDto> {
}
