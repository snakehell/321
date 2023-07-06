package com.icicall.lukoil.superproject.db.counterparties.routenodes;

import com.icicall.lukoil.superproject.application.counterparties.routenodes.CounterpartyRouteNodeLinkerQuery;
import com.icicall.lukoil.superproject.common.web.counterparties.routenodes.CounterpartyRouteNodeLinkerSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.tables.CounterpartiesRouteNodes.COUNTERPARTIES_ROUTE_NODES;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyRouteNodeLinkerQueryImpl implements CounterpartyRouteNodeLinkerQuery {
    Jooq jooq;

    @Override
    public List<RouteNode> perform(CounterpartyRouteNodeLinkerSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(ROUTE_NODES)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, RouteNode.class);
    }

    private Condition buildCondition(CounterpartyRouteNodeLinkerSearchCriteria searchCriteria) {
        Condition condition = DSL.noCondition();

        if (StringUtils.hasText(searchCriteria.getNameOrKnoteTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameOrKnoteTemplate());

            condition = condition.and(ROUTE_NODES.NAME.likeIgnoreCase(template)
                    .or(ROUTE_NODES.KNOTE.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(ROUTE_NODES.CODE.eq(searchCriteria.getCode()));
        }

        condition = condition.and(DSL.notExists(
                selectOne()
                .from(COUNTERPARTIES_ROUTE_NODES)
                        .where(COUNTERPARTIES_ROUTE_NODES.COUNTERPARTY_ID.eq(searchCriteria.getCounterpartyId()))
                        .and(COUNTERPARTIES_ROUTE_NODES.ROUTE_NODE_ID.eq(ROUTE_NODES.ID))));

        return condition;
    }
}
