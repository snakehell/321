package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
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

import java.util.UUID;

@Mapper(uses = {
        OrderServiceMapper.class,
        RouteMapper.class,
        CountryMapper.class,
        CounterpartyMapper.class,
        SalesPlacesMapper.class,
        DocumentMapper.class,
        StatusMapper.class
})
public abstract class ShippingDocumentMapper
        extends AbstractEntityMapper<ShippingDocument, ShippingDocumentDto, UUID>
        implements DtoMapper<ShippingDocument, ShippingDocumentDto> {

    @Override
    @Mapping(target = "orderNumber", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paymentAssignmentNumber", ignore = true)
    @Mapping(target = "paymentAssignmentDate", ignore = true)
    @Mapping(target = "routeTelegramNumber", ignore = true)
    @Mapping(target = "routeTelegramDate", ignore = true)
    @Mapping(target = "route", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "services", ignore = true)
    @Mapping(target = "texts", ignore = true)
    public abstract ShippingDocument mapToEntity(ShippingDocumentDto dto);

    @Override
    protected ShippingDocument newInstance() {
        return new ShippingDocument();
    }
}
