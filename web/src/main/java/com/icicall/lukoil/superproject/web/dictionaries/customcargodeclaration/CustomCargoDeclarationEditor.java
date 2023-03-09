package com.icicall.lukoil.superproject.web.dictionaries.customcargodeclaration;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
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
public class CustomCargoDeclarationEditor implements EditorController<CustomCargoDeclarationDto> {

    @Getter
    CustomCargoDeclarationDto customCargoDeclaration;

    final CustomCargoDeclarationService customCargoDeclarationService;

    @Override
    public void prepare(CustomCargoDeclarationDto customCargoDeclaration) {
        this.customCargoDeclaration = customCargoDeclaration;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
