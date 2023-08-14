package com.icicall.lukoil.superproject.application.customcargodeclarations.types;

import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomDeclarationType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomDeclarationTypeService {
    CustomDeclarationTypes customDeclarationTypes;

    public Optional<CustomDeclarationType> findByCode(String code) {
        return customDeclarationTypes.findByCode(code);
    }
}
