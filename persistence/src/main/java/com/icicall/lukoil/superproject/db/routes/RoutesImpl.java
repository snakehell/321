package com.icicall.lukoil.superproject.db.routes;

import com.icicall.lukoil.superproject.application.routes.Routes;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_SECTIONS;
import static com.icicall.lukoil.superproject.db.Tables.TARIFF_SECTIONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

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
    public Collection<Route> getAll(RouteSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(ROUTES)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, Route.class);
    }

    @Override
    public Route get(@NonNull UUID id) {
        return entityManager.find(Route.class, id);
    }

    @Override
    @Transactional
    public Route add(Route route) {
        return entityManager.merge(route);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        Route route = entityManager.find(Route.class, id);
        entityManager.remove(route);
    }

    private Condition buildCondition(RouteSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(ROUTES.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(ROUTES.NAME.likeIgnoreCase(template));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(ROUTES.ACTIVE.eq(searchCriteria.getActive()));
        }

        return condition;
    }

    @Override
    public Optional<Route> findByTariffSectionCode(String tariffSectionCode) {
        val query = jooq.create()
                .selectFrom(ROUTES)
                .where(exists(selectOne()
                        .from(TARIFF_SECTIONS)
                        .join(ROUTE_SECTIONS).on(TARIFF_SECTIONS.ID.eq(ROUTE_SECTIONS.TARIFF_SECTION_ID))
                        .where(ROUTE_SECTIONS.ROUTE_ID.eq(ROUTES.ID)
                                .and(TARIFF_SECTIONS.CODE.eq(tariffSectionCode)))))
                .limit(1);

        return jooq.fetchOptional(query, Route.class);
    }
}
