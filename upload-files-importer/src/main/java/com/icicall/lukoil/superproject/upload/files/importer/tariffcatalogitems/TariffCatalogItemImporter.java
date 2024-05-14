package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemImporter {
    TariffSectionService tariffSectionService;
    TariffCatalogItemValidationStrategy tariffCatalogItemValidationStrategy;
    TariffCatalogItemSearchStrategy tariffCatalogItemSearchStrategy;
    TariffCatalogItemMergeStrategy tariffCatalogItemMergeStrategy;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    public Collection<Status<TariffSection>> doImport(Collection<TariffCatalogItemDto> dtos) {
        Collection<Status<TariffSection>> statuses = new ArrayList<>();

        dtos.stream()
                .collect(groupingBy(TariffCatalogItemDto::getTariffId, toList()))
                .forEach((key, value) -> statuses.add(importer.importData(value, getTariffCatalogItemConfig())));

        return statuses;
    }

    private Config<Collection<TariffCatalogItemDto>, TariffSection> getTariffCatalogItemConfig() {
        return new Config<>(tariffCatalogItemValidationStrategy,
                tariffCatalogItemSearchStrategy,
                TariffSection::new,
                tariffCatalogItemMergeStrategy,
                (entity, status) -> Optional.of(tariffSectionService.save(entity)));
    }
}
