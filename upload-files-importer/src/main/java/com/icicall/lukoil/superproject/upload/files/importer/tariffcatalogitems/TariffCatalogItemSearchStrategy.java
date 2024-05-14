package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemSearchStrategy
        implements EntitySearchStrategy<Collection<TariffCatalogItemDto>, TariffSection> {
    TariffSectionService tariffSectionService;

    @Override
    public TariffSection findCorrespondingEntity(Collection<TariffCatalogItemDto> dtos,
                                                 Status.Builder<TariffSection> status) {
        Optional<TariffSection> found = dtos.stream()
                .findFirst()
                .map(TariffCatalogItemDto::getTariffId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf)
                .flatMap(tariffSectionService::findByCode);

        return found.orElse(null);

    }
}
