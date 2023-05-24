package com.icicall.lukoil.superproject.application.servicepayments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.ServicePaymentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class ServicePaymentMapper implements DtoMapper<ServicePayment, ServicePaymentDto> {

    @Override
    @Mapping(target = "orderService", ignore = true)
    public abstract ServicePaymentDto mapToDto(ServicePayment entity);
}
