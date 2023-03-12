package com.icicall.lukoil.superproject.web.filesloading;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentService;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Faces;
import org.primefaces.event.ToggleEvent;
import org.primefaces.model.Visibility;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.stream.Collectors;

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
    final UploadDocumentEventService uploadDocumentEventService;
    final UploadDocumentService uploadDocumentService;
    final ResourceBundle enumsBundle;

    final Map<DataType, List<ColumnModel>> columnModels = new EnumMap<>(DataType.class);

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
        joiner.add("Data type: " + getEnumDescriptionFromBundle(enumsBundle, dto.getDataType()));
        joiner.add("Status: " + getEnumDescriptionFromBundle(enumsBundle, dto.getStatus()));
        joiner.add("Upload username: " + dto.getUploadUsername());
        joiner.add("Upload timestamp: " + dto.getUploadTimestamp());
        joiner.add("Processing username: " + dto.getProcessedUsername());
        joiner.add("Processing timestamp: " + dto.getProcessedTimestamp());

        return joiner.toString();
    }

    public void updatePositions(ToggleEvent event) {
        UploadDocumentEventDto dto = (UploadDocumentEventDto) event.getData();

        if (dto != null) {
            if (event.getVisibility() == Visibility.HIDDEN) {
                dto.setPositions(null);
            } else if (event.getVisibility() == Visibility.VISIBLE) {
                dto.setPositions(uploadDocumentEventService.getFileContent(dto.getId()));
            }
        }
    }

    public List<ColumnModel> getColumns(DataType dataType) {
        if (dataType == null) {
            return Collections.emptyList();
        }
        return columnModels.computeIfAbsent(dataType, this::buildColumns);
    }

    private List<ColumnModel> buildColumns(DataType dataType) {
        return Arrays.stream(dataType.getClazz().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TemplateField.class))
                .map(f -> new ColumnModel(f.getName()))
                .collect(Collectors.toList());
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        LocalDate uploadFrom = YearMonth.now().atDay(1);
        LocalDate uploadTo = LocalDate.now();
        LocalDate processedFrom = YearMonth.now().atDay(1);
        LocalDate processedTo = LocalDate.now();
        DataType dataType;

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
