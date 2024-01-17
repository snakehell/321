package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
import org.mapstruct.Mapper;

@Mapper
public abstract class UserRestrictionMapper
        extends AbstractEntityMapper<UserRestriction, UserRestrictionDto, String>
        implements DtoMapper<UserRestriction, UserRestrictionDto> {

    @Override
    protected UserRestriction newInstance() {
        return new UserRestriction();
    }
}
