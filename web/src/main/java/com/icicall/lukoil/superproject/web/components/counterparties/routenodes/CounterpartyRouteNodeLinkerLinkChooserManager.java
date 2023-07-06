package com.icicall.lukoil.superproject.web.components.counterparties.routenodes;

import com.icicall.lukoil.superproject.application.counterparties.routenodes.CounterpartyRouteNodeLinkerQuery;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.counterparties.routenodes.CounterpartyRouteNodeLinkerSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyRouteNodeLinkerLinkChooserManager {

    CounterpartyRouteNodeLinkerQuery counterpartyRouteNodeLinkerQuery;
    RouteNodeMapper mapper;

    public List<RouteNodeDto> search(CounterpartyRouteNodeLinkerSearchCriteria searchCriteria) {
        return counterpartyRouteNodeLinkerQuery.perform(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
