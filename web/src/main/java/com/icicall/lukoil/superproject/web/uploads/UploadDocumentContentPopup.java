package com.icicall.lukoil.superproject.web.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventService;
import com.icicall.lukoil.superproject.common.uploads.TemplateField;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.web.filesloading.ColumnModel;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadDocumentContentPopup {
    final UploadDocumentEventService uploadDocumentEventService;

    @Getter
    List<? extends UploadDocumentContentDto> positions;
    @Getter
    List<ColumnModel> columns;

    public boolean prepare(UploadDocumentEventDto uploadDocumentEventDto) {
        positions = uploadDocumentEventService.getFileContent(uploadDocumentEventDto.getId());
        columns = Arrays.stream(uploadDocumentEventDto.getDataType().getClazz().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TemplateField.class))
                .map(f -> new ColumnModel(f.getName()))
                .collect(Collectors.toList());
        return true;
    }
}
