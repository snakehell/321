package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.tariffs.TariffMapper;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto.TariffSectionDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {
        CounterpartyMapper.class,
        TariffMapper.class})
public abstract class TariffSectionMapper
        extends AbstractEntityMapper<TariffSection, TariffSectionDto, UUID>
        implements DtoMapper<TariffSection, TariffSectionDto> {

    @AfterMapping
    protected TariffSectionDto bind(@MappingTarget TariffSectionDtoBuilder builder) {
        TariffSectionDto dto = builder.build();

        dto.getTariffs()
                .forEach(t -> t.setTariffSection(dto));

        return dto;
    }

    @AfterMapping
    protected TariffSection bind(@MappingTarget TariffSection tariffSection) {
        tariffSection.getTariffs()
                .forEach(t -> t.setTariffSection(tariffSection));

        return tariffSection;
    }

    @Override
    protected TariffSection newInstance() {
        return new TariffSection();
    }
}
