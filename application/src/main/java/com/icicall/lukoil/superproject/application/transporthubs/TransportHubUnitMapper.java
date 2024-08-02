package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubUnitDto;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHubUnit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        RouteNodeMapper.class,
        ShipmentConditionMapper.class
})
public abstract class TransportHubUnitMapper extends AbstractEntityMapper<TransportHubUnit, TransportHubUnitDto, UUID>
        implements DtoMapper<TransportHubUnit, TransportHubUnitDto> {

    @Mapping(target = "transportHub", ignore = true)
    public abstract TransportHubUnit mapToEntity(TransportHubUnitDto transportHubUnitDto);

    @Override
    protected TransportHubUnit newInstance() {
        return new TransportHubUnit();
    }
}
