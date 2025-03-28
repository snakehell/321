package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto.AuthorityDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.Authority;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {AuthorityDocumentMapper.class})
public abstract class AuthorityMapper
        extends AbstractEntityMapper<Authority, AuthorityDto, UUID>
        implements DtoMapper<Authority, AuthorityDto> {

    @Override
    @Mapping(target = "responsiblePerson", ignore = true)
    public abstract AuthorityDto mapToDto(Authority entity);

    @Override
    @FullMapping
    @Mapping(target = "responsiblePerson", ignore = true)
    @Mapping(target = "documents", qualifiedBy = FullMapping.class)
    public abstract Authority mapToEntity(AuthorityDto dto);

    @AfterMapping
    protected AuthorityDto bind(@MappingTarget AuthorityDtoBuilder authorityDtoBuilder) {
        AuthorityDto authorityDto = authorityDtoBuilder.build();

        authorityDto.getDocuments()
                .forEach(p -> p.setAuthority(authorityDto));
        return authorityDto;
    }
}
