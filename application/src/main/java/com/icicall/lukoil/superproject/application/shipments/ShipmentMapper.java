package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import org.mapstruct.Mapper;

@Mapper(uses = {
        MaterialTechnicalResourceMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class
})
public abstract class ShipmentMapper {
    abstract ShipmentDto mapToDto(Shipment entity);
}
