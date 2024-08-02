package com.icicall.lukoil.superproject.web.filesloading;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.upload.files.importer.UploadDocumentImporter;
import com.icicall.lukoil.superproject.upload.files.importer.config.UploadDocumentImportProcessingConfig;
import com.icicall.lukoil.superproject.web.converters.DataTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.UploadDocumentEventStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.function.Consumer;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.comparing;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FilesLoadingManager {
    final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    final UploadDocumentEventService uploadDocumentEventService;
    final UploadDocumentService uploadDocumentService;
    final UploadDocumentImporter uploadDocumentImporter;
    final ResourceBundle enumsBundle;
    final ResourceBundle portalBundle;
    final DataTableContextSorter dataTableContextSorter;

    @Getter
    final Filters filters;
    @Getter
    List<UploadDocumentEventDto> items = Collections.emptyList();

    public void update() {
        items = uploadDocumentEventService.getAll(filters.toSearchCriteria());
        sortItems();
        filters.save();
    }

    /**
     * Если потребуются перемещаемые колонки в таблице, то необходимо будет отслеживать фазу цикла (viewIsCreated).
     */
    private void sortItems() {
        final Consumer<List<UploadDocumentEventDto>> sorter = items ->
                items.sort(comparing(UploadDocumentEventDto::getUploadTimestamp, nullsLast(reverseOrder()))
                        .thenComparing(UploadDocumentEventDto::getProcessedTimestamp, nullsFirst(reverseOrder())));

        dataTableContextSorter.sort(DataTablePath.FILES_LOADING, sorter, items, true);
    }

    public void downloadDocument(UploadDocumentEventDto dto) throws IOException {
        UploadDocumentDto document = uploadDocumentService.getDocumentDtoByHeaderId(dto.getUploadDocumentHeaderId());
        byte[] documentBytes = document.getContent();
        Faces.sendFile(documentBytes, dto.getFileName(), true);
    }

    public String buildDetails(UploadDocumentEventDto dto) {
        StringJoiner joiner = new StringJoiner(System.lineSeparator());

        joiner.add("ID: " + dto.getId());
        joiner.add("File name: " + dto.getFileName());
        joiner.add("Content type: " + dto.getContentType());
        joiner.add("File size: " + dto.getSize());
        joiner.add("Description: " + dto.getDescription());

        if (dto.getDataType() != null) {
            joiner.add("Data type: " + getEnumDescriptionFromBundle(enumsBundle, dto.getDataType()));
        }

        joiner.add("Status: " + getEnumDescriptionFromBundle(enumsBundle, dto.getStatus()));
        joiner.add("Upload username: " + dto.getUploadUsername());

        if (dto.getUploadTimestamp() != null) {
            joiner.add("Upload timestamp: " + dto.getUploadTimestamp().format(dateTimeFormatter));
        }

        joiner.add("Processing username: " + dto.getProcessedUsername());

        if (dto.getProcessedTimestamp() != null) {
            joiner.add("Processing timestamp: " + dto.getProcessedTimestamp().format(dateTimeFormatter));
        }

        return joiner.toString();
    }

    //TODO: setup data types as wp settings
    public boolean isReimportAvailable(UploadDocumentEventDto dto) {
        return dto != null
                && dto.getStatus() == UploadDocumentEventStatus.PROCESSING_ERROR
                && !dto.isSuspended()
                && (dto.getDataType() != DataType.TRANSSHIPMENT_ACT_UPLOADS
                    || dto.getDataType() != DataType.MIGRATION_TRANSSHIPMENT_ACT_UPLOADS);
    }

    public void reimport(UploadDocumentEventDto dto) {
        if (dto != null) {
            UploadDocumentEventDto actual = uploadDocumentEventService.get(dto.getId());
            if (isReimportAvailable(actual)) {
                uploadDocumentImporter.reimportData(dto, UploadDocumentImportProcessingConfig.importQuietly());
            } else {
                ToastAssistant.showInfo(portalBundle.getString("operationFailedError"));
            }
        }
    }

    public void onDataTypeChange() {
        if (!isDataTemplateAvailable()) {
            filters.setDataTemplate(null);
        }
    }

    public boolean isDataTemplateAvailable() {
        return filters.getDataType() != null
                && filters.getDataType() != DataType.TN_MPDOC
                && filters.getDataType() != DataType.TN_DOP_MP
                && filters.getDataType() != DataType.TN_TARIFF_CATALOG;
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<String> templateFilter;
        WorkplaceFilter<LocalDate> uploadFromFilter;
        WorkplaceFilter<LocalDate> uploadToFilter;
        WorkplaceFilter<LocalDate> processedFromFilter;
        WorkplaceFilter<LocalDate> processedToFilter;
        WorkplaceFilter<DataType> dataTypeFilter;
        WorkplaceFilter<Collection<UploadDocumentEventStatus>> eventStatusesFilter;
        WorkplaceFilter<String>  dataTemplateFilter;


        String template;
        LocalDate uploadFrom;
        LocalDate uploadTo;
        LocalDate processedFrom;
        LocalDate processedTo;
        DataType dataType;
        List<UploadDocumentEventStatus> eventStatuses;
        String dataTemplate;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       StringFilterConverter stringFilterConverter,
                       DataTypeFilterConverter dataTypeFilterConverter,
                       UploadDocumentEventStatusesFilterConverter eventStatusesFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            createFilters(stringFilterConverter, dataTypeFilterConverter, eventStatusesFilterConverter);

            setFiltersValues();
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   DataTypeFilterConverter dataTypeFilterConverter,
                                   UploadDocumentEventStatusesFilterConverter eventStatusesFilterConverter) {

            templateFilter = new WorkplaceFilter<>("templateFilter", stringFilterConverter);
            uploadFromFilter = WorkplaceFilter.ofLocalDate("uploadFromFilter");
            uploadToFilter = WorkplaceFilter.ofLocalDate("uploadToFilter");
            processedFromFilter = WorkplaceFilter.ofLocalDate("processedFromFilter");
            processedToFilter = WorkplaceFilter.ofLocalDate("processedToFilter");
            dataTypeFilter = new WorkplaceFilter<>("dataTypeFilter", dataTypeFilterConverter);
            eventStatusesFilter = new WorkplaceFilter<>("eventStatusesFilter", eventStatusesFilterConverter);
            dataTemplateFilter = new WorkplaceFilter<>("dataTemplateFilter", stringFilterConverter);
        }

        private void setFiltersValues() {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            uploadFrom = workplaceSettings.getFilterValue(uploadFromFilter)
                    .orElseGet(DateUtils::getStartOfCurrentMonth);
            uploadTo = workplaceSettings.getFilterValue(uploadToFilter)
                    .orElseGet(LocalDate::now);
            processedFrom = workplaceSettings.getFilterValue(processedFromFilter)
                    .orElseGet(DateUtils::getStartOfCurrentMonth);
            processedTo = workplaceSettings.getFilterValue(processedToFilter)
                    .orElseGet(LocalDate::now);
            dataType = workplaceSettings.getFilterValue(dataTypeFilter)
                    .orElse(null);
            eventStatuses = new ArrayList<>(workplaceSettings.getFilterValue(eventStatusesFilter)
                    .orElseGet(ArrayList::new));
            dataTemplate = workplaceSettings.getFilterValue(dataTemplateFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(uploadFromFilter, uploadFrom);
            workplaceSettings.setFilterValue(uploadToFilter, uploadTo);
            workplaceSettings.setFilterValue(processedFromFilter, processedFrom);
            workplaceSettings.setFilterValue(processedToFilter, processedTo);
            workplaceSettings.setFilterValue(dataTypeFilter, dataType);
            workplaceSettings.setFilterValue(eventStatusesFilter, eventStatuses);
            workplaceSettings.setFilterValue(dataTemplateFilter, dataTemplate);
            workplaceSettings.save();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .template(strip(template))
                    .uploadFrom(uploadFrom)
                    .uploadTo(uploadTo)
                    .processedFrom(processedFrom)
                    .processedTo(processedTo)
                    .dataType(dataType)
                    .eventStatuses(eventStatuses)
                    .dataTemplate(strip(dataTemplate))
                    .build();
        }
    }
}
