package com.icicall.lukoil.superproject.web.dictionaries.loadinginstructiondocumnets;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypeService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDocumentTypeEditor implements EditorController<LoadingInstructionDocumentTypeDto> {
    final LoadingInstructionDocumentTypeService service;

    @Getter
    LoadingInstructionDocumentTypeDto loadingInstructionDocumentType;

    @Override
    public void prepare(LoadingInstructionDocumentTypeDto dto) {
        this.loadingInstructionDocumentType = dto;
    }

    @Override
    public void save() {
        service.save(loadingInstructionDocumentType);
    }
}
