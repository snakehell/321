package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.countries.CountryMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlacesMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        ContractMapper.class,
        MaterialTechnicalResourceNodeMapper.class,
        CountryMapper.class,
        CounterpartyMapper.class,
        SalesPlacesMapper.class,
        RouteNodeMapper.class
})
public abstract class TransportationOrderMapper
        extends AbstractEntityMapper<TransportationOrder, TransportationOrderDto, UUID>
        implements DtoMapper<TransportationOrder, TransportationOrderDto> {

    @Override
    @Mapping(target = "planBatch", ignore = true)
    public abstract TransportationOrderDto mapToDto(TransportationOrder entity);

    @Override
    @FullMapping
    @Mapping(target = "planBatch", ignore = true)
    public abstract TransportationOrder mapToEntity(TransportationOrderDto dto);
}
