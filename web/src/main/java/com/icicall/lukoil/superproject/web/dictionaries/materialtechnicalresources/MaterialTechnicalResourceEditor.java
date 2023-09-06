package com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceEditor implements EditorController<MaterialTechnicalResourceDto> {
    final MaterialTechnicalResourceService service;
    @Getter
    MaterialTechnicalResourceDto mtr;

    @Override
    public void prepare(MaterialTechnicalResourceDto mtr) {
        this.mtr = mtr;
    }

    @Override
    public void save() {
        service.save(mtr);
    }
}
