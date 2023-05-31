package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteSaveStrategy implements EntitySaveStrategy<Route> {
    RouteService routeService;
    TariffSectionService tariffSectionService;

    @Override
    public Optional<Route> save(Route entity, Status.Builder<Route> status) {
        entity.getRouteSections()
                .forEach(rs -> {
                    TariffSection tariffSection = tariffSectionService.save(rs.getTariffSection());
                    rs.setTariffSection(tariffSection);
                });
        return Optional.of(routeService.save(entity));
    }
}
