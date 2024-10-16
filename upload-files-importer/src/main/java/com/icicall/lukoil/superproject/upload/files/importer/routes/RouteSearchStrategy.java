package com.icicall.lukoil.superproject.upload.files.importer.routes;

import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto.Fields;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteSearchStrategy implements EntitySearchStrategy<Collection<TariffSectionDto>, Route> {
    ResourceBundle filesImporterMessagesBundle;
    RouteService routeService;

    @Override
    public Optional<Route> findCorrespondingEntity(Collection<TariffSectionDto> dto,
                                                   UploadResult.Builder<Route> status) {
        Optional<String> routeCode = dto.stream()
                .findFirst()
                .map(TariffSectionDto::getRouteId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);
        Optional<Route> found = routeCode.flatMap(routeService::findByCode);

        if (found.isPresent()) {
            return found;
        }

        if (routeCode.isPresent()) {
            status.addError(Category.MISSING_ENTITY,
                    Fields.routeId,
                    routeCode.get(),
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), routeCode.get()));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.routeId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.routeId));
        }

        return Optional.empty();
    }
}
