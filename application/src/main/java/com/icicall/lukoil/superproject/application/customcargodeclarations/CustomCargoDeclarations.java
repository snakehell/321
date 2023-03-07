package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface CustomCargoDeclarations {

    Optional<CustomCargoDeclaration> findByNumber(@NonNull String number);

    CustomCargoDeclaration add(CustomCargoDeclaration contract);

    CustomCargoDeclaration get(UUID id);

    Collection<CustomCargoDeclaration> getAll(@NonNull CustomCargoDeclarationSearchCriteria searchCriteria);
}
