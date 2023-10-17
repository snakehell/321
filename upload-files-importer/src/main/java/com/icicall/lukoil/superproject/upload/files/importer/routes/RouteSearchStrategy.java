package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteSearchStrategy implements EntitySearchStrategy<Collection<TariffSectionDto>, Route> {
    ResourceBundle filesImporterMessagesBundle;
    RouteService routeService;

    @Override
    public Route findCorrespondingEntity(Collection<TariffSectionDto> dto, Status.Builder<Route> status) {
        Optional<Route> found = dto.stream()
                .findFirst()
                .map(TariffSectionDto::getRouteId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf)
                .flatMap(routeService::findByCode);

        if (found.isPresent()) {
            return found.get();
        }

        String routeId = dto.stream()
                .findFirst()
                .map(TariffSectionDto::getRouteId)
                .orElse(null);

        status.addValidationError(TariffSectionDto.Fields.routeId,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), routeId));
        return null;
    }
}
