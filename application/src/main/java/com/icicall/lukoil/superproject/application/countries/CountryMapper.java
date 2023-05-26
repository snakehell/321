package com.icicall.lukoil.superproject.application.countries;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import org.mapstruct.Mapper;

@Mapper
public abstract class CountryMapper implements DtoMapper<Country, CountryDto> {
}
