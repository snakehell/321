package com.icicall.lukoil.superproject.application.shipmentconditions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class ShipmentConditionMapper
        extends AbstractEntityMapper<ShipmentCondition, ShipmentConditionDto, UUID>
        implements DtoMapper<ShipmentCondition, ShipmentConditionDto> {
}
