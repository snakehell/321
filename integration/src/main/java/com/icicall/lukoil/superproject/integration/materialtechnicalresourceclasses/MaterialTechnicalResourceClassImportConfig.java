package com.icicall.lukoil.superproject.integration.materialtechnicalresourceclasses;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.materialtechnicalresourceclasses.MaterialTechnicalResourceClassService;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses.MaterialTechnicalResourceClass;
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
public class MaterialTechnicalResourceClassImportConfig {
    Validator validator;
    MaterialTechnicalResourceClassSearchStrategy searchStrategy;
    MaterialTechnicalResourceClassMergeStrategy mergeStrategy;
    MaterialTechnicalResourceClassService service;

    @Bean
    public Config<MaterialTechnicalResourceClassDto, MaterialTechnicalResourceClass>
                                            materialTechnicalResourceClassImportConfiguration() {

        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                MaterialTechnicalResourceClass::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
