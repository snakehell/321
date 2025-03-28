package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityMapper;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto.ResponsiblePersonDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {AuthorityMapper.class, CounterpartyMapper.class})
public abstract class ResponsiblePersonsMapper
        extends AbstractEntityMapper<ResponsiblePerson, ResponsiblePersonDto, UUID>
        implements DtoMapper<ResponsiblePerson, ResponsiblePersonDto> {

    @Override
    @FullMapping
    @Mapping(target = "authorities", qualifiedBy = FullMapping.class)
    public abstract ResponsiblePerson mapToEntity(ResponsiblePersonDto dto);

    @AfterMapping
    protected ResponsiblePersonDto bind(@MappingTarget ResponsiblePersonDtoBuilder responsiblePersonDtoBuilder) {
        ResponsiblePersonDto responsiblePersonDto = responsiblePersonDtoBuilder.build();

        responsiblePersonDto.getAuthorities()
                .forEach(p -> p.setResponsiblePerson(responsiblePersonDto));
        return responsiblePersonDto;
    }
}
