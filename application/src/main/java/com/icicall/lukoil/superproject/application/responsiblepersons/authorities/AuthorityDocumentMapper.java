package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {CounterpartyMapper.class})
public abstract class AuthorityDocumentMapper
        extends AbstractEntityMapper<AuthorityDocument, AuthorityDocumentDto, UUID>
        implements DtoMapper<AuthorityDocument, AuthorityDocumentDto> {

    @Mapping(target = "authority", ignore = true)
    public abstract AuthorityDocumentDto mapToDto(AuthorityDocument entity);

    @Override
    @FullMapping
    @Mapping(target = "authority", ignore = true)
    public abstract AuthorityDocument mapToEntity(AuthorityDocumentDto dto);
}
