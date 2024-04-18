package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {CounterpartyMapper.class})
public abstract class ResponsiblePersonShortMapper
        extends AbstractEntityMapper<ResponsiblePerson, ResponsiblePersonDto, UUID>
        implements DtoMapper<ResponsiblePerson, ResponsiblePersonDto> {

    @Override
    @Mapping(target = "authorities", ignore = true)
    public abstract ResponsiblePersonDto mapToDto(ResponsiblePerson entity);

    @Override
    @Mapping(target = "authorities", ignore = true)
    public abstract ResponsiblePerson mapToEntity(ResponsiblePersonDto dto);

    @Override
    protected ResponsiblePerson newInstance() {
        return new ResponsiblePerson();
    }
}
