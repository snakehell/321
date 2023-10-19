package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface Routes {

    Collection<Route> getAll(RouteSearchCriteria searchCriteria);

    Route get(@NonNull UUID id);

    Optional<Route> findByCode(String code);

    Optional<Route> findByTariffSectionCode(String tariffSectionCode);

    Route add(Route route);

    void remove(@NonNull UUID id);
}
