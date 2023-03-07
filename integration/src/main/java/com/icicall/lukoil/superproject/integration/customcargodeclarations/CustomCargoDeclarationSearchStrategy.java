package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomCargoDeclarationSearchStrategy
        implements EntitySearchStrategy<CustomCargoDeclarationDto, CustomCargoDeclaration> {

    CustomCargoDeclarationService service;

    @Override
    public CustomCargoDeclaration findCorrespondingEntity(CustomCargoDeclarationDto customCargoDeclarationDto,
                                                         Status.Builder<CustomCargoDeclaration> builder) {
        return service.findByNumber(customCargoDeclarationDto.getCustomCargoDeclarationId())
                .orElse(null);
    }
}
