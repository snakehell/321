package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {CounterpartyMapper.class, AuthorityShortMapper.class})
public abstract class AuthorityDocumentFullMapper
        extends AbstractEntityMapper<AuthorityDocument, AuthorityDocumentDto, UUID>
        implements DtoMapper<AuthorityDocument, AuthorityDocumentDto> {

    public abstract AuthorityDocumentDto mapToDto(AuthorityDocument entity);

    public abstract AuthorityDocument mapToEntity(AuthorityDocumentDto dto);

    @Override
    protected AuthorityDocument newInstance() {
        return new AuthorityDocument();
    }
}
