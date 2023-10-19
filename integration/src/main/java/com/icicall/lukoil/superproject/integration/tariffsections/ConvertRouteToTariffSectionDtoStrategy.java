package com.icicall.lukoil.superproject.integration.tariffsections;

import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.stream.Collectors;

public class ConvertRouteToTariffSectionDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<Route>, Collection<TariffSectionDto>> {

    @Override
    public Collection<TariffSectionDto> convert(
            Collection<Route> routes, ExportResult.Builder exportResult) {
        return routes.stream()
                .flatMap(r -> r.getRouteSections().stream())
                .map(RouteSection::getTariffSection)
                .map(t -> {
                    TariffSectionDto dto = new TariffSectionDto();

                    dto.setCode(t.getCode());
                    dto.setName(t.getName());

                    //TODO: resolve deleted sign

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
