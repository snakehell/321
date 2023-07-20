package com.icicall.lukoil.superproject.web.filesloading;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.web.converters.DataTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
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
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.StringJoiner;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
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
    final ResourceBundle enumsBundle;

    @Getter
    final Filters filters;
    @Getter
    List<UploadDocumentEventDto> items = Collections.emptyList();

    public void update() {
        items = uploadDocumentEventService.getAll(filters.toSearchCriteria());

        items.sort(comparing(UploadDocumentEventDto::getUploadTimestamp, nullsLast(reverseOrder()))
                .thenComparing(UploadDocumentEventDto::getUploadUsername, nullsFirst(naturalOrder()))
                .thenComparing(UploadDocumentEventDto::getProcessedTimestamp, nullsFirst(naturalOrder()))
                .thenComparing(UploadDocumentEventDto::getProcessedUsername, nullsFirst(naturalOrder()))
                .thenComparing(UploadDocumentEventDto::getFileName, nullsFirst(naturalOrder())));

        filters.save();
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

        String userName;
        String template;
        LocalDate uploadFrom = YearMonth.now().atDay(1);
        LocalDate uploadTo = LocalDate.now();
        LocalDate processedFrom = YearMonth.now().atDay(1);
        LocalDate processedTo = LocalDate.now();
        DataType dataType;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       StringFilterConverter stringFilterConverter,
                       DataTypeFilterConverter dataTypeFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.userName = currentUser.getUsername();

            createFilters(stringFilterConverter,
                          dataTypeFilterConverter);

            setFiltersValues();
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                              DataTypeFilterConverter dataTypeFilterConverter) {

            templateFilter = new WorkplaceFilter<>("templateFilter", stringFilterConverter);
            uploadFromFilter = WorkplaceFilter.ofLocalDate("uploadFromFilter");
            uploadToFilter = WorkplaceFilter.ofLocalDate("uploadToFilter");
            processedFromFilter = WorkplaceFilter.ofLocalDate("processedFromFilter");
            processedToFilter = WorkplaceFilter.ofLocalDate("processedToFilter");
            dataTypeFilter = new WorkplaceFilter<>("dataTypeFilter", dataTypeFilterConverter);
        }

        private void setFiltersValues() {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            uploadFrom = workplaceSettings.getFilterValue(uploadFromFilter)
                    .orElse(DateUtils.getStartOfCurrentMonth());
            uploadTo = workplaceSettings.getFilterValue(uploadToFilter)
                    .orElse(LocalDate.now());
            processedFrom = workplaceSettings.getFilterValue(processedFromFilter)
                    .orElse(DateUtils.getStartOfCurrentMonth());
            processedTo = workplaceSettings.getFilterValue(processedToFilter)
                    .orElse(LocalDate.now());
            dataType = workplaceSettings.getFilterValue(dataTypeFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(uploadFromFilter, uploadFrom);
            workplaceSettings.setFilterValue(uploadToFilter, uploadTo);
            workplaceSettings.setFilterValue(processedFromFilter, processedFrom);
            workplaceSettings.setFilterValue(processedToFilter, processedTo);
            workplaceSettings.setFilterValue(dataTypeFilter, dataType);
            workplaceSettings.save();
        }

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .template(template)
                    .uploadFrom(uploadFrom)
                    .uploadTo(uploadTo)
                    .processedFrom(processedFrom)
                    .processedTo(processedTo)
                    .dataType(dataType)
                    .build();
        }
    }
}
