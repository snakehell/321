package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ShipmentConditionMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class,
        TankerMapper.class
})
public abstract class ShipmentMapper extends AbstractEntityMapper<Shipment, ShipmentDto, UUID>
        implements DtoMapper<Shipment, ShipmentDto> {

    @Override
    @FullMapping
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "tanker")
    @Mapping(target = "arrivalPoint")
    @Mapping(target = "arrivalDate")
    @Mapping(target = "forwardingTerminationPoint")
    @Mapping(target = "forwardingTerminationDate")
    @Mapping(target = "borderCrossingPoint")
    @Mapping(target = "borderCrossingDate")
    public abstract Shipment mapToEntity(ShipmentDto dto);
}
