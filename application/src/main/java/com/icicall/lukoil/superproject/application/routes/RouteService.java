package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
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
    IntegrationRequestService integrationRequestService;
    RequestedEntitiesFindQuery<Route> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<Route> integrationResponseProcessableCheckQuery;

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

    @Transactional
    public void export(@NonNull List<RouteDto> routes) {
        routes.stream()
                .map(RouteDto::getId)
                .forEach(this::export);
    }

    @Transactional
    public void export(@NonNull UUID routeId) {
        integrationRequestService.post(DataFlow.TARIFF_SECTIONS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return routeId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                RouteIntegrationRequestStatus::new);
    }

    public Collection<Route> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public Route getRouteByTariffSection(@NonNull String tariffSectionCode) {
        return routes.findByTariffSectionCode(tariffSectionCode)
                .orElseThrow(() -> new NoSuchElementException("Unknown tariff section code " + tariffSectionCode));
    }
}
