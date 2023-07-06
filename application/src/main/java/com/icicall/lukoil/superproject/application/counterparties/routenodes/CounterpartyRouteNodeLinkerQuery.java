package com.icicall.lukoil.superproject.application.counterparties.routenodes;

import com.icicall.lukoil.superproject.common.web.counterparties.routenodes.CounterpartyRouteNodeLinkerSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.util.List;

public interface CounterpartyRouteNodeLinkerQuery {
    List<RouteNode> perform(CounterpartyRouteNodeLinkerSearchCriteria searchCriteria);
}
