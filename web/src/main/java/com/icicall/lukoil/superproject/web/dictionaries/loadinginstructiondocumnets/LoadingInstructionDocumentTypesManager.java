package com.icicall.lukoil.superproject.web.dictionaries.loadinginstructiondocumnets;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypeService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.enums.InstructionType.OTHERS;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDocumentTypesManager implements Serializable {
    final LoadingInstructionDocumentTypeService service;

    @Getter
    final Filters filters;

    @Getter
    List<LoadingInstructionDocumentTypeDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = service.getReports(filters.toSearchCriteria());
    }

    public LoadingInstructionDocumentTypeDto create() {
        return LoadingInstructionDocumentTypeDto.builder()
                .instructionType(OTHERS)
                .build();
    }

    public LoadingInstructionDocumentTypeDto get(@NonNull UUID id) {
        return service.get(id);
    }

    public void remove(LoadingInstructionDocumentTypeDto dto) {
        items.remove(dto);
        service.remove(dto.getId());
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;

        public LoadingInstructionDocumentTypeSearchCriteria toSearchCriteria() {
            return new LoadingInstructionDocumentTypeSearchCriteria(strip(template));
        }
    }
}
