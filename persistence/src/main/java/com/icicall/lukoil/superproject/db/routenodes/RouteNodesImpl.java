package com.icicall.lukoil.superproject.db.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodesImpl implements RouteNodes {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<RouteNode> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(ROUTE_NODES)
                .where(ROUTE_NODES.CODE.eq(code));

        return jooq.fetchOptional(query, RouteNode.class);
    }

    @Override
    @Transactional
    public RouteNode add(RouteNode routeNode) {
        return entityManager.merge(routeNode);
    }
}
