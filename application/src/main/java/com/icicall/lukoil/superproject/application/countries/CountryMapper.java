package com.icicall.lukoil.superproject.application.countries;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class CountryMapper extends AbstractEntityMapper<Country, CountryDto, UUID>
        implements DtoMapper<Country, CountryDto> {
}
