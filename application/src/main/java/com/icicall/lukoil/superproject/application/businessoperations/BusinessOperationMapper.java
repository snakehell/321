package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionMapper;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {ShipmentConditionMapper.class})
public abstract class BusinessOperationMapper
        extends AbstractEntityMapper<BusinessOperation, BusinessOperationDto, UUID>
        implements DtoMapper<BusinessOperation, BusinessOperationDto> {
}
