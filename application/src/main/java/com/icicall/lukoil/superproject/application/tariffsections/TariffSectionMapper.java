package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.tariffs.TariffMapper;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto.TariffSectionDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(uses = {
        CounterpartyMapper.class,
        TariffMapper.class})
public abstract class TariffSectionMapper {
    abstract TariffSectionDto mapToDto(TariffSection entity);

    abstract TariffSection mapToEntity(TariffSectionDto dto);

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
}
