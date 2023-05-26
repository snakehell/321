package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.orderservices.OrderServiceMapper;
import com.icicall.lukoil.superproject.application.routes.RouteMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        OrderServiceMapper.class,
        RouteMapper.class
})
public abstract class TransportationOrderMapper
        extends AbstractEntityMapper<TransportationOrder, TransportationOrderDto, UUID>
        implements DtoMapper<TransportationOrder, TransportationOrderDto> {

    @Override
    @Mapping(target = "planBatch", ignore = true)
    public abstract TransportationOrderDto mapToDto(TransportationOrder entity);

    @Override
    @Mapping(target = "planBatch", ignore = true)
    @Mapping(target = "services", ignore = true)
    public abstract TransportationOrder mapToEntity(TransportationOrderDto dto);

    @Override
    protected TransportationOrder newInstance() {
        return new TransportationOrder();
    }
}
