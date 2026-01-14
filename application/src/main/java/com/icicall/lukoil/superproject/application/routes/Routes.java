package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;

public interface Routes {

    Route get(@NonNull UUID id);

    Optional<Route> findByCode(String code);

    Optional<Route> findByTariffSectionCode(String tariffSectionCode);

    Route add(Route route);

    void remove(@NonNull UUID id);
}
