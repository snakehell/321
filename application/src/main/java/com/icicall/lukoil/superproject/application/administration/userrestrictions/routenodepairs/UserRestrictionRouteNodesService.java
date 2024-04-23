package com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs;

import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionRouteNodesDto;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionRouteNodes;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionRouteNodesService {
    UserRestrictionRouteNodesQuery routeNodesQuery;
    UserRestrictionRouteNodesMapper mapper;

    public UserRestrictionRouteNodesDto get(UUID id) {
        return mapper.mapToDto(routeNodesQuery.get(id));
    }

    @Transactional
    public UserRestrictionRouteNodes save(UserRestrictionRouteNodesDto routeNodes) {
        return routeNodesQuery.add(mapper.mapToEntity(routeNodes));
    }

    @Transactional
    public void remove(UUID id) {
        routeNodesQuery.remove(id);
    }
}
