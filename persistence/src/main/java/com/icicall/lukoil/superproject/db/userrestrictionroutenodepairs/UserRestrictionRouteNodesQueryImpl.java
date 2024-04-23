package com.icicall.lukoil.superproject.db.userrestrictionroutenodepairs;

import com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs.UserRestrictionRouteNodesQuery;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionRouteNodes;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionRouteNodesQueryImpl implements UserRestrictionRouteNodesQuery {
    EntityManager entityManager;

    @Override
    public UserRestrictionRouteNodes get(@NonNull UUID id) {
        return entityManager.find(UserRestrictionRouteNodes.class, id);
    }

    @Override
    @Transactional
    public UserRestrictionRouteNodes add(UserRestrictionRouteNodes routeNodesPair) {
        return entityManager.merge(routeNodesPair);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        UserRestrictionRouteNodes removeCandidate = get(id);
        entityManager.remove(removeCandidate);
    }
}
