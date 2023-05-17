package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class TransportationOrderMapper
        extends AbstractEntityMapper<TransportationOrder, TransportationOrderDto, UUID>
        implements DtoMapper<TransportationOrder, TransportationOrderDto> {
    @Override
    protected TransportationOrder newInstance() {
        return new TransportationOrder();
    }
}
