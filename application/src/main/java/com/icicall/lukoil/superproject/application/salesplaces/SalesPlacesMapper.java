package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.countries.CountryMapper;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {CountryMapper.class, CounterpartyMapper.class})
public abstract class SalesPlacesMapper
        extends AbstractEntityMapper<SalesPlace, SalesPlaceDto, UUID>
        implements DtoMapper<SalesPlace, SalesPlaceDto> {
    @Override
    protected SalesPlace newInstance() {
        return new SalesPlace();
    }
}
