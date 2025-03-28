package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = ShipmentConditionMapper.class)
public abstract class TransshipmentActTypeMapper
        extends AbstractEntityMapper<TransshipmentActType, TransshipmentActTypeDto, UUID>
        implements DtoMapper<TransshipmentActType, TransshipmentActTypeDto> {
}
