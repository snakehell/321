package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonShortMapper;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.Authority;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {ResponsiblePersonShortMapper.class})
public abstract class AuthorityShortMapper
        extends AbstractEntityMapper<Authority, AuthorityDto, UUID>
        implements DtoMapper<Authority, AuthorityDto> {

    @Override
    @Mapping(target = "documents", ignore = true)
    public abstract AuthorityDto mapToDto(Authority entity);

    @Override
    @Mapping(target = "documents", ignore = true)
    public abstract Authority mapToEntity(AuthorityDto dto);

    @Override
    protected Authority newInstance() {
        return new Authority();
    }
}
