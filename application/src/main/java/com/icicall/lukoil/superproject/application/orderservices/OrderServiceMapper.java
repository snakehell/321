package com.icicall.lukoil.superproject.application.orderservices;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.servicepayments.ServicePaymentMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.OrderServiceDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = ServicePaymentMapper.class)
public abstract class OrderServiceMapper implements DtoMapper<OrderService, OrderServiceDto> {

    @Override
    @Mapping(target = "transportationOrder", ignore = true)
    public abstract OrderServiceDto mapToDto(OrderService entity);
}
