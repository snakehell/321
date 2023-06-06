package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.currencies.CurrencyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        CurrencyMapper.class})
public abstract class TariffMapper
        extends AbstractEntityMapper<Tariff, TariffDto, UUID>
        implements DtoMapper<Tariff, TariffDto> {

    @Mapping(target = "tariffSection", ignore = true)
    public abstract TariffDto mapToDto(Tariff tariff);

    @Mapping(target = "tariffSection", ignore = true)
    public abstract Tariff mapToEntity(TariffDto tariffDto);

    @Override
    protected Tariff newInstance() {
        return new Tariff();
    }
}
