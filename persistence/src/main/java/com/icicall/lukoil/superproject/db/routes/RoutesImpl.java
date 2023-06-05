package com.icicall.lukoil.superproject.db.routes;

import com.icicall.lukoil.superproject.application.routes.Routes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.ROUTES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoutesImpl implements Routes {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Route> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(ROUTES)
                .where(ROUTES.CODE.eq(code));

        return jooq.fetchOptional(query, Route.class);
    }

    @Override
    @Transactional
    public Route add(Route route) {
        return entityManager.merge(route);
    }
}
