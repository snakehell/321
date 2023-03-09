package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomCargoDeclarationImportConfig {
    Validator validator;
    CustomCargoDeclarationMergeStrategy mergeStrategy;
    CustomCargoDeclarationSearchStrategy searchStrategy;
    CustomCargoDeclarationService service;

    @Bean
    public Config<CustomCargoDeclarationDto, CustomCargoDeclaration> customCargoDeclarationImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                CustomCargoDeclaration::new,
                mergeStrategy,
                (entity, status) -> Optional.of(service.save(entity)));
    }
}
