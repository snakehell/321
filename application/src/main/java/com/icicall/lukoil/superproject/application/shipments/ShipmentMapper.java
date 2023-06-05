package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import org.mapstruct.Mapper;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class
})
public abstract class ShipmentMapper implements DtoMapper<Shipment, ShipmentDto> {
}
