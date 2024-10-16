package com.icicall.lukoil.superproject.upload.files.importer.tariffcatalogitems;

import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import com.icicall.lukoil.superproject.upload.files.importer.impl.Config;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoValidationStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.EntitySearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.impl.UploadDocumentStagedImporter;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ProcessingStatusUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffCatalogItemImporter {
    TariffSectionService tariffSectionService;
    DtoValidationStrategy<Collection<TariffCatalogItemDto>> tariffCatalogItemValidationStrategy;
    EntitySearchStrategy<Collection<TariffCatalogItemDto>, TariffSection> tariffCatalogItemSearchStrategy;
    DtoMergeStrategy<Collection<TariffCatalogItemDto>, TariffSection> tariffCatalogItemMergeStrategy;
    UploadDocumentStagedImporter importer;

    public Collection<UploadResult<TariffSection>> doImport(Collection<TariffCatalogItemDto> dtos) {
        Collection<UploadResult<TariffSection>> statuses = new ArrayList<>();

        dtos.stream()
                .collect(groupingBy(TariffCatalogItemDto::getTariffId, toList()))
                .forEach((key, value) -> {
                    UploadResult<TariffSection> status = importer.importData(value, getTariffCatalogItemConfig());
                    statuses.add(status);

                    ProcessingStatusUtils.fillProcessingStatus(value, status);
                });

        return statuses;
    }

    private Config<Collection<TariffCatalogItemDto>, TariffSection> getTariffCatalogItemConfig() {
        return new Config<>(tariffCatalogItemValidationStrategy,
                tariffCatalogItemSearchStrategy,
                TariffSection::new,
                tariffCatalogItemMergeStrategy,
                (entity, status) -> tariffSectionService.save(entity));
    }
}
