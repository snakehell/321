package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import org.mapstruct.Mapper;

@Mapper(uses = ShipmentConditionMapper.class)
public abstract class TransshipmentActTypeMapper implements DtoMapper<TransshipmentActType, TransshipmentActTypeDto> {
}
