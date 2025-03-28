package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.tankertypes.TankerSubSubTypeMapper;
import com.icicall.lukoil.superproject.application.tankertypes.TankerSubTypeMapper;
import com.icicall.lukoil.superproject.application.tankertypes.TankerTypeMapper;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Comparator;

@Mapper(uses = {
        TankerTypeMapper.class,
        TankerSubTypeMapper.class,
        TankerSubSubTypeMapper.class,
        TankerNameMapper.class})
public abstract class TankerMapper extends AbstractEntityMapper<Tanker, TankerDto, Integer>
        implements DtoMapper<Tanker, TankerDto> {

    @Override
    @FullMapping
    @Mapping(target = "tankerNames", qualifiedBy = FullMapping.class)
    public abstract Tanker mapToEntity(TankerDto dto);

    @AfterMapping
    protected TankerDto bind(@MappingTarget TankerDto.TankerDtoBuilder tankerDtoBuilder) {
        TankerDto tankerDto = tankerDtoBuilder.build();

        TankerNameDto activeTankerName = tankerDto.getTankerNames()
                .stream()
                .max(Comparator.comparing(TankerNameDto::getSinceDate))
                .orElseThrow(() -> new IllegalStateException("Empty tanker names collection"));

        tankerDto.setEnglishName(activeTankerName.getEnglishName());
        tankerDto.setName(activeTankerName.getName());

        return tankerDto;
    }
}
