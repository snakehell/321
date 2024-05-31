package com.icicall.lukoil.superproject.integration.tariffsections;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

@Slf4j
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

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<Route> entity,
                                                      Collection<TariffSectionDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>();

        for (Route route : entity) {
            Collection<TariffSectionDto> dto = find(route, requestDto);
            if (!dto.isEmpty()) {
                bodies.add(convert(route, dto, objectMapper));
            } else {
                log.error("Integration tariff section DTOs of route {} not found", route.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(Route route,
                                           Collection<TariffSectionDto> dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(route.getId().toString());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private Collection<TariffSectionDto> find(Route entity, Collection<TariffSectionDto> requestDto) {
        val sectionFilter = entity.getRouteSections()
                .stream()
                .map(RouteSection::getTariffSection)
                .map(TariffSection::getCode)
                .collect(Collectors.toList());

        return requestDto.stream()
                .filter(d -> sectionFilter.contains(d.getCode()))
                .collect(Collectors.toList());
    }
}
