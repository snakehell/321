package com.icicall.lukoil.superproject.web.dictionaries.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;

@Mapper
public abstract class AuthorityCopyStrategy implements CopyStrategy<AuthorityDto> {
}
