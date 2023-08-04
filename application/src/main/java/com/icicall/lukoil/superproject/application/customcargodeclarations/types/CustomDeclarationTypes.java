package com.icicall.lukoil.superproject.application.customcargodeclarations.types;

import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomDeclarationType;
import lombok.NonNull;

import java.util.Optional;

public interface CustomDeclarationTypes {
    Optional<CustomDeclarationType> findByCode(@NonNull String code);
}
