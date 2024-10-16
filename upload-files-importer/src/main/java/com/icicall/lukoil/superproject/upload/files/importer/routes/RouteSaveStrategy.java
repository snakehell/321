package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySaveStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteSaveStrategy implements EntitySaveStrategy<Route> {
    RouteService routeService;
    TariffSectionService tariffSectionService;

    @Override
    public Route save(Route entity, UploadResult.Builder<Route> status) {
        entity.getRouteSections()
                .forEach(rs -> {
                    TariffSection tariffSection = tariffSectionService.save(rs.getTariffSection());
                    rs.setTariffSection(tariffSection);
                });
        return routeService.save(entity);
    }
}
