package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.web.converters.ExternalEncodingDictionaryBelongingConverter;
import com.icicall.lukoil.superproject.web.converters.ExternalEncodingDictionaryDocumentTypeConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExternalEncodingDictionaryManager {

    final ExternalEncodingDictionaryService externalEncodingDictionaryService;
    final DataTableContextSorter dataTableContextSorter;

    @Getter
    final Filters filters;

    @Getter
    List<ExternalEncodingDictionaryDto> items;

    boolean viewIsCreated = false;

    @PostConstruct
    public void init() {
        update();
        viewIsCreated = true;
    }

    public void update() {
        items = externalEncodingDictionaryService.getAll(filters.toSearchCriteria());

        sortItems();
        filters.save();
    }

    private void sortItems() {
        final Consumer<List<ExternalEncodingDictionaryDto>> sorter = items ->
                items.sort(Comparator.comparing(ExternalEncodingDictionaryDto::getDocumentType,
                                nullsLast(naturalOrder()))
                        .thenComparing(ExternalEncodingDictionaryDto::getDescription, nullsLast(naturalOrder())));

        dataTableContextSorter.sort(DataTablePath.EXTERNAL_ENCODING_DICTIONARY, sorter, items, viewIsCreated);
    }

    public ExternalEncodingDictionaryDto create() {
        return ExternalEncodingDictionaryDto.builder()
                .build();
    }

    public ExternalEncodingDictionaryDto get(UUID id) {
        return externalEncodingDictionaryService.get(id);
    }

    public void remove(ExternalEncodingDictionaryDto dto) {
        items.remove(dto);
        externalEncodingDictionaryService.remove(dto.getId());
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<ExternalEncodingDictionaryBelonging> belongingFilter;
        WorkplaceFilter<String> externalCodeFilter;
        WorkplaceFilter<ExternalEncodingDictionaryDocumentType> documentTypeFilter;
        WorkplaceFilter<String> dictionaryCodeFilter;

        ExternalEncodingDictionaryBelonging belonging;
        String externalCode;
        ExternalEncodingDictionaryDocumentType documentType;
        String dictionaryCode;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       StringFilterConverter stringFilterConverter,
                       ExternalEncodingDictionaryBelongingConverter eedBelongingFilterConverter,
                       ExternalEncodingDictionaryDocumentTypeConverter eedDocumentTypeFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            createFilters(stringFilterConverter,
                          eedBelongingFilterConverter,
                          eedDocumentTypeFilterConverter);

            setFiltersValues();
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   ExternalEncodingDictionaryBelongingConverter eedBelongingFilterConverter,
                                   ExternalEncodingDictionaryDocumentTypeConverter eedDocumentTypeFilterConverter) {

            belongingFilter = new WorkplaceFilter<>("belongingFilter", eedBelongingFilterConverter);
            externalCodeFilter = new WorkplaceFilter<>("externalCodeFilter", stringFilterConverter);
            documentTypeFilter = new WorkplaceFilter<>("documentTypeFilter", eedDocumentTypeFilterConverter);
            dictionaryCodeFilter = new WorkplaceFilter<>("dictionaryCodeFilter", stringFilterConverter);
        }

        private void setFiltersValues() {
            belonging = workplaceSettings.getFilterValue(belongingFilter)
                    .orElse(null);
            externalCode = workplaceSettings.getFilterValue(externalCodeFilter)
                    .orElse(null);
            documentType = workplaceSettings.getFilterValue(documentTypeFilter)
                    .orElse(null);
            dictionaryCode = workplaceSettings.getFilterValue(dictionaryCodeFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(belongingFilter, belonging);
            workplaceSettings.setFilterValue(externalCodeFilter, externalCode);
            workplaceSettings.setFilterValue(documentTypeFilter, documentType);
            workplaceSettings.setFilterValue(dictionaryCodeFilter, dictionaryCode);
            workplaceSettings.save();
        }

        public ExternalEncodingDictionarySearchCriteria toSearchCriteria() {
            List<String> dictionaryCodes = dictionaryCode != null
                    ? List.of(strip(dictionaryCode))
                    : null;

            return ExternalEncodingDictionarySearchCriteria.builder()
                    .belonging(belonging)
                    .externalCode(strip(externalCode))
                    .documentType(documentType)
                    .dictionaryCodes(dictionaryCodes)
                    .build();
        }
    }
}
