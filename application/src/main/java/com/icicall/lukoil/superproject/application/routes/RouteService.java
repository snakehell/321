package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteService {
    Routes routes;
    RouteMapper mapper;

    public List<RouteDto> getAll(RouteSearchCriteria searchCriteria) {
        return routes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public RouteDto get(@NonNull UUID id) {
        return mapper.mapToDto(routes.get(id));
    }

    @Transactional
    public Route ensure(String code, Supplier<Route> defaultRouteSupplier) {
        return routes.findByCode(code)
                .orElseGet(() -> routes.add(defaultRouteSupplier.get()));
    }

    public Optional<Route> findByCode(String code) {
        return routes.findByCode(code);
    }

    @Transactional
    public Route save(RouteDto route) {
        return routes.add(mapper.mapToEntity(route));
    }

    @Transactional
    public Route save(Route route) {
        return routes.add(route);
    }

    @Transactional
    public void remove(UUID id) {
        routes.remove(id);
    }
}
