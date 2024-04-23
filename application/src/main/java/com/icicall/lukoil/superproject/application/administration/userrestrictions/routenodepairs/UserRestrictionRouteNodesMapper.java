package com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionRouteNodesDto;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionRouteNodes;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {RouteNodeMapper.class})
public abstract class UserRestrictionRouteNodesMapper
        extends AbstractEntityMapper<UserRestrictionRouteNodes, UserRestrictionRouteNodesDto, UUID>
        implements DtoMapper<UserRestrictionRouteNodes, UserRestrictionRouteNodesDto> {

    @Override
    protected UserRestrictionRouteNodes newInstance() {
        return new UserRestrictionRouteNodes();
    }
}
