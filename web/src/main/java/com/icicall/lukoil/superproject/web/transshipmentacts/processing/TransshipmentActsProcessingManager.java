package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.lukoil.superproject.application.uploads.UploadConfigurationService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.application.uploads.transshipmentacts.TransshipmentActUploadService;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadConfigurationDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.TransshipmentActUploadEventDto;
import com.icicall.lukoil.superproject.web.converters.filterconverters.UploadConfigurationFilterConverter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.uploads.DataType.TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.comparing;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActsProcessingManager implements Serializable {
    final TransshipmentActUploadService transshipmentActUploadService;
    final UploadDocumentService uploadDocumentService;
    final DataTableContextSorter dataTableContextSorter;

    @Getter
    final Filters filters;
    @Getter
    final List<UploadConfigurationDto> uploadConfigurations;
    @Getter
    final List<UploadStatus> eventStatuses;

    @Getter
    List<TransshipmentActUploadEventDto> items = Collections.emptyList();

    public TransshipmentActsProcessingManager(TransshipmentActUploadService transshipmentActUploadService,
                                              UploadDocumentService uploadDocumentService,
                                              UploadConfigurationService uploadConfigurationService,
                                              DataTableContextSorter dataTableContextSorter,
                                              Filters filters) {
        this.transshipmentActUploadService = transshipmentActUploadService;
        this.uploadDocumentService = uploadDocumentService;
        this.dataTableContextSorter = dataTableContextSorter;
        this.filters = filters;

        uploadConfigurations = uploadConfigurationService.find(TRANSSHIPMENT_ACT_UPLOADS);
        uploadConfigurations.sort(Comparator.comparing(UploadConfigurationDto::getName));

        eventStatuses = List.of(UploadStatus.PARSED,
                UploadStatus.PARSING_ERROR,
                UploadStatus.PROCESSED,
                UploadStatus.PARTIALLY_PROCESSED,
                UploadStatus.PROCESSING_ERROR,
                UploadStatus.SUCCESS,
                UploadStatus.ERROR_ON_SAVE,
                UploadStatus.SYS_ERROR);
    }

    public void update() {
        items = transshipmentActUploadService.getAll(filters.toSearchCriteria());
        sortItems();
        filters.save();
    }

    /**
     * Если потребуются перемещаемые колонки в таблице, то необходимо будет отслеживать фазу цикла (viewIsCreated).
     */
    public void sortItems() {
        final Consumer<List<TransshipmentActUploadEventDto>> sorter = items ->
                items.sort(comparing(TransshipmentActUploadEventDto::getProcessedTimestamp, nullsLast(reverseOrder()))
                        .thenComparing(TransshipmentActUploadEventDto::getUploadTimestamp, nullsFirst(reverseOrder()))
                        .thenComparing(TransshipmentActUploadEventDto::getId));

        dataTableContextSorter.sort(DataTablePath.TRANSSHIPMENT_ACTS_PROCESSING.getDataTableId(), sorter, items, true);
    }

    public void downloadDocument(TransshipmentActUploadEventDto dto) throws IOException {
        UploadDocumentDto document = uploadDocumentService.getDocumentDtoByHeaderId(dto.getUploadDocumentHeaderId());
        byte[] documentBytes = document.getContent();
        Faces.sendFile(documentBytes, dto.getFileName(), true);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<String> templateFilter;
        final WorkplaceFilter<LocalDate> uploadFromFilter;
        final WorkplaceFilter<LocalDate> uploadToFilter;
        final WorkplaceFilter<LocalDate> processedFromFilter;
        final WorkplaceFilter<LocalDate> processedToFilter;
        final WorkplaceFilter<UploadConfigurationDto> uploadConfigurationFilter;
        final WorkplaceFilter<Collection<UploadStatus>> eventStatusesFilter;
        final WorkplaceFilter<String> dataTemplateFilter;

        final String userCompanyCode;

        String template;
        LocalDate processedFrom;
        LocalDate processedTo;
        LocalDate uploadFrom;
        LocalDate uploadTo;
        UploadConfigurationDto uploadConfiguration;
        List<UploadStatus> eventStatuses;
        String dataTemplate;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       UploadConfigurationFilterConverter uploadConfigurationFilterConverter,
                       User currentUser,
                       UserService userService) {
            this.workplaceSettings = workplaceSettings;

            templateFilter = WorkplaceFilter.ofString("templateFilter");
            processedFromFilter = WorkplaceFilter.ofLocalDate("processedFromFilter");
            processedToFilter = WorkplaceFilter.ofLocalDate("processedToFilter");
            uploadFromFilter = WorkplaceFilter.ofLocalDate("uploadFromFilter");
            uploadToFilter = WorkplaceFilter.ofLocalDate("uploadToFilter");
            uploadConfigurationFilter =
                    new WorkplaceFilter<>("uploadConfigurationFilter", uploadConfigurationFilterConverter);
            eventStatusesFilter = WorkplaceFilter.ofEnumCollection("eventStatusesFilter",
                    UploadStatus.class);
            dataTemplateFilter = WorkplaceFilter.ofString("dataTemplateFilter");
            userCompanyCode = userService.build(currentUser.getId(), true)
                    .getEnclosedInformation()
                    .getCompanyId();

            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            processedFrom = workplaceSettings.getFilterValue(processedFromFilter)
                    .orElseGet(LocalDate::now);
            processedTo = workplaceSettings.getFilterValue(processedToFilter)
                    .orElseGet(LocalDate::now);
            uploadFrom = workplaceSettings.getFilterValue(uploadFromFilter)
                    .orElse(null);
            uploadTo = workplaceSettings.getFilterValue(uploadToFilter)
                    .orElse(null);
            uploadConfiguration = workplaceSettings.getFilterValue(uploadConfigurationFilter)
                    .orElse(null);
            eventStatuses = new ArrayList<>(workplaceSettings.getFilterValue(eventStatusesFilter)
                    .orElseGet(ArrayList::new));
            dataTemplate = workplaceSettings.getFilterValue(dataTemplateFilter)
                    .orElse(null);
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(processedFromFilter, processedFrom);
            workplaceSettings.setFilterValue(processedToFilter, processedTo);
            workplaceSettings.setFilterValue(uploadFromFilter, uploadFrom);
            workplaceSettings.setFilterValue(uploadToFilter, uploadTo);
            workplaceSettings.setFilterValue(uploadConfigurationFilter, uploadConfiguration);
            workplaceSettings.setFilterValue(eventStatusesFilter, eventStatuses);
            workplaceSettings.setFilterValue(dataTemplateFilter, dataTemplate);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            template = null;
            processedFrom = LocalDate.now();
            processedTo = LocalDate.now();
            uploadFrom = null;
            uploadTo = null;
            uploadConfiguration = null;
            eventStatuses = new ArrayList<>();
            dataTemplate =  null;
        }

        public SearchCriteria toSearchCriteria() {
            UUID uploadConfigurationId = uploadConfiguration == null
                    ? null
                    : uploadConfiguration.getId();

            return SearchCriteria.builder()
                    .template(strip(template))
                    .processedFrom(processedFrom)
                    .processedTo(processedTo)
                    .uploadFrom(uploadFrom)
                    .uploadTo(uploadTo)
                    .uploadConfigurationId(uploadConfigurationId)
                    .eventStatuses(eventStatuses)
                    .dataTemplate(strip(dataTemplate))
                    .userCompanyCode(userCompanyCode)
                    .build();
        }
    }
}
