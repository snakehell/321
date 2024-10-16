package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto.Fields;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.routes.RouteSection;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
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

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteMergeStrategy implements DtoMergeStrategy<Collection<TariffSectionDto>, Route> {
    ResourceBundle filesImporterMessagesBundle;
    CounterpartyService counterpartyService;
    TariffSectionService tariffSectionService;

    @Override
    public void merge(Collection<TariffSectionDto> dto, Route entity, UploadResult.Builder<Route> status) {
        Collection<RouteSection> routeSections = new ArrayList<>();

        dto.forEach(d -> {
            Optional<String> tariffSectionCode = ConversionUtils.convertToInteger(d.getTariffSectionId())
                    .map(String::valueOf);
            if (tariffSectionCode.isPresent()) {
                String code = tariffSectionCode.get();
                RouteSection routeSection = getRouteSection(entity, code);
                map(routeSection, d, status);
                routeSections.add(routeSection);
            } else {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.tariffSectionId,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffSectionId));
            }
        });

        entity.setRouteSections(routeSections);
    }

    private RouteSection getRouteSection(Route route, String tariffSectionCode) {
        return route.getRouteSections()
                .stream()
                .filter(rs -> Objects.equals(rs.getTariffSection().getCode(), tariffSectionCode))
                .findFirst()
                .orElseGet(() -> new RouteSection(buildTariffSection(route, tariffSectionCode)));
    }

    private TariffSection buildTariffSection(Route route, String tariffSectionCode) {
        return tariffSectionService.findByCode(tariffSectionCode)
                .orElseGet(() -> new TariffSection(tariffSectionCode, route.getCargoType()));
    }

    private void map(RouteSection routeSection, TariffSectionDto dto, UploadResult.Builder<Route> status) {
        routeSection.setOrdinal(ConversionUtils.convertToExistInteger(dto.getTariffSectionOrderNumber()));

        TariffSection tariffSection = routeSection.getTariffSection();

        if (StringUtils.hasText(dto.getTariffSectionName())) {
            tariffSection.setName(dto.getTariffSectionName().strip());
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.tariffSectionName,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffSectionName));
        }

        Optional<String> serviceProviderCode = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf);
        Optional<Counterparty> foundServiceProvider =
                serviceProviderCode.flatMap(c -> counterpartyService.findByCode(c, TN));

        if (foundServiceProvider.isPresent()) {
            tariffSection.setServiceProvider(foundServiceProvider.get());
        } else if (serviceProviderCode.isPresent()) {
            val code = serviceProviderCode.get();
            status.addError(Category.MISSING_MAPPING,
                    Fields.serviceProviderId,
                    code,
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
        } else {
            tariffSection.setServiceProvider(null);
        }
    }
}
