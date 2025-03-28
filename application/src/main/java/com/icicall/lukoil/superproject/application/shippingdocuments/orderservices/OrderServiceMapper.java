package com.icicall.lukoil.superproject.application.shippingdocuments.orderservices;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.servicepayments.ServicePaymentMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.OrderServiceDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import org.mapstruct.Mapper;

@Mapper(uses = {
        ServicePaymentMapper.class,
        CounterpartyMapper.class})
public abstract class OrderServiceMapper implements DtoMapper<OrderService, OrderServiceDto> {
}
