package com.icicall.lukoil.superproject.integration.materialtechnicalresources;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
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
public class MaterialTechnicalResourceImportConfig {
    Validator validator;
    MaterialTechnicalResourceSearchStrategy searchStrategy;
    MaterialTechnicalResourceMergeStrategy mergeStrategy;
    MaterialTechnicalResourceService service;

    @Bean
    public Config<MaterialTechnicalResourceDto, MaterialTechnicalResource>
                                    materialTechnicalResourceImportConfiguration() {

        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                MaterialTechnicalResource::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
