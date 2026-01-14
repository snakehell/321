package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto.TariffSectionDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(uses = CounterpartyMapper.class)
public abstract class TariffSectionForChooserMapper implements DtoMapper<TariffSection, TariffSectionDto> {

    @Override
    @Mapping(target = "tariffs", ignore = true)
    public abstract TariffSectionDto mapToDto(TariffSection entity);

    @AfterMapping
    protected TariffSectionDto bind(@MappingTarget TariffSectionDtoBuilder builder) {
        TariffSectionDto dto = builder.build();

        dto.getTariffs()
                .forEach(t -> t.setTariffSection(dto));

        return dto;
    }
}
