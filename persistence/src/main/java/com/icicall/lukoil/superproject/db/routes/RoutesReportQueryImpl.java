package com.icicall.lukoil.superproject.db.routes;

import com.icicall.lukoil.superproject.application.routes.RoutesReportQuery;
import com.icicall.lukoil.superproject.common.web.routes.RouteReportDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.ROUTES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoutesReportQueryImpl implements RoutesReportQuery {
    Jooq jooq;

    @Override
    public List<RouteReportDto> perform(@NonNull RouteSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select(ROUTES.ID,
                        ROUTES.NAME,
                        ROUTES.CODE,
                        ROUTES.ACTIVE)
                .from(ROUTES)
                .where(buildCondition(searchCriteria));

        return query.fetch(record -> RouteReportDto.builder()
                .id(record.get(ROUTES.ID))
                .name(record.get(ROUTES.NAME))
                .code(record.get(ROUTES.CODE))
                .active(record.get(ROUTES.ACTIVE))
                .build());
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
}
