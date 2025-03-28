package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.currencies.CurrencyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceMapper;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceMapper.class,
        CurrencyMapper.class})
public abstract class TariffMapper extends AbstractEntityMapper<Tariff, TariffDto, UUID>
        implements DtoMapper<Tariff, TariffDto> {

    @Mapping(target = "tariffSection", ignore = true)
    public abstract TariffDto mapToDto(Tariff tariff);

    @Override
    @FullMapping
    @Mapping(target = "tariffSection", ignore = true)
    public abstract Tariff mapToEntity(TariffDto tariffDto);
}
