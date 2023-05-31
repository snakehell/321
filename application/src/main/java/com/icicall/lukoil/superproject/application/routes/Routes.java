package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.domain.main.routes.Route;

import java.util.Optional;

public interface Routes {

    Optional<Route> findByCode(String code);

    Route add(Route route);
}
