package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ExternalCodeUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteMergeStrategy implements DtoMergeStrategy<Collection<TariffSectionDto>, Route> {
    ResourceBundle filesImporterMessagesBundle;
    CounterpartyService counterpartyService;

    @Override
    public void merge(Collection<TariffSectionDto> dto, Route entity, Builder<Route> status) {
        Collection<RouteSection> routeSections = new ArrayList<>();

        dto.forEach(d -> {
            RouteSection routeSection = findRouteSection(entity, d.getTariffSectionId())
                    .orElseGet(() -> new RouteSection(new TariffSection(entity.getCargoType())));
            map(routeSection, d, status);
            routeSections.add(routeSection);
        });

        entity.setRouteSections(routeSections);
    }

    private Optional<RouteSection> findRouteSection(Route route, String tariffSectionId) {
        String code = ExternalCodeUtils.convertToInteger(tariffSectionId)
                .map(String::valueOf)
                .orElse(null);
        return route.getRouteSections()
                .stream()
                .filter(rs -> Objects.equals(rs.getTariffSection().getCode(), code))
                .findFirst();
    }

    private void map(RouteSection routeSection, TariffSectionDto dto, Builder<Route> status) {
        routeSection.setOrdinal(ExternalCodeUtils.convertToInteger(dto.getTariffSectionOrderNumber()).get());

        TariffSection tariffSection = routeSection.getTariffSection();

        if (StringUtils.hasText(dto.getTariffSectionName())) {
            tariffSection.setName(dto.getTariffSectionName().trim());
        }

        if (!StringUtils.hasText(tariffSection.getCode())) {
            val code = ExternalCodeUtils.convertToInteger(dto.getTariffSectionId())
                    .map(String::valueOf)
                    .get();
            tariffSection.setCode(code);
        }

        Optional<Counterparty> foundServiceProvider = ExternalCodeUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf)
                .flatMap(c -> counterpartyService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (foundServiceProvider.isPresent()) {
            tariffSection.setServiceProvider(foundServiceProvider.get());
        } else if (StringUtils.hasText(dto.getServiceProviderId())) {
            status.addValidationError(TariffSectionDto.Fields.serviceProviderId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getServiceProviderId()));
        } else {
            tariffSection.setServiceProvider(null);
        }
    }
}
