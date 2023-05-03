package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.application.currencies.CurrencyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        CurrencyMapper.class})
public abstract class TariffMapper {

    @Mapping(target = "tariffSection", ignore = true)
    public abstract TariffDto mapToDto(Tariff tariff);

    @Mapping(target = "tariffSection", ignore = true)
    public abstract Tariff mapToEntity(TariffDto tariffDto);
}
