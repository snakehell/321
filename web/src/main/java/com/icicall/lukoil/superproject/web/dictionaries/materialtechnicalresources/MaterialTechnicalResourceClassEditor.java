package com.icicall.lukoil.superproject.web.dictionaries.materialtechnicalresources;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourceclasses.MaterialTechnicalResourceClassDto;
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
public class MaterialTechnicalResourceClassEditor implements EditorController<MaterialTechnicalResourceClassDto> {

    @Getter
    MaterialTechnicalResourceClassDto mtrClass;

    @Override
    public void prepare(MaterialTechnicalResourceClassDto mtrClass) {
        this.mtrClass = mtrClass;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
