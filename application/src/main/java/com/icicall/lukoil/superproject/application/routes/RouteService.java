package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.Supplier;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteService {
    Routes routes;

    @Transactional
    public Route ensure(String code, Supplier<Route> defaultRouteSupplier) {
        return routes.findByCode(code)
                .orElseGet(() -> routes.add(defaultRouteSupplier.get()));
    }

    public Optional<Route> findByCode(String code) {
        return routes.findByCode(code);
    }

    @Transactional
    public Route save(Route route) {
        return routes.add(route);
    }
}
