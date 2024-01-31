package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionElementDto;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionElement;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class UserRestrictionElementMapper
        extends AbstractEntityMapper<UserRestrictionElement, UserRestrictionElementDto, UUID>
        implements DtoMapper<UserRestrictionElement, UserRestrictionElementDto> {

    @Override
    protected UserRestrictionElement newInstance() {
        return new UserRestrictionElement();
    }
}
