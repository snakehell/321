package com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionRouteNodes;
import lombok.NonNull;

import java.util.UUID;

public interface UserRestrictionRouteNodesQuery {
    UserRestrictionRouteNodes get(@NonNull UUID id);

    UserRestrictionRouteNodes add(UserRestrictionRouteNodes routeNodesPair);

    void remove(@NonNull UUID id);
}
