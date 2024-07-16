package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.countries.CountryMapper;
import com.icicall.lukoil.superproject.application.routes.RouteMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.orderservices.OrderServiceMapper;
import com.icicall.lukoil.superproject.application.shippingdocuments.statuses.StatusMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {
        OrderServiceMapper.class,
        RouteMapper.class,
        CountryMapper.class,
        CounterpartyMapper.class,
        SalesPlacesMapper.class,
        DocumentMapper.class,
        StatusMapper.class
})
public abstract class ShippingDocumentMapper implements DtoMapper<ShippingDocument, ShippingDocumentDto> {

    @Override
    @Mapping(target = "paymentOrderStatus", source = "paymentAssignmentStatus.paymentOrderStatus")
    public abstract ShippingDocumentDto mapToDto(ShippingDocument entity);
}
