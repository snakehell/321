package com.icicall.lukoil.superproject.integration.subsoillicences;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.subsoillicences.SubsoilLicenceService;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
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
public class SubsoilLicenceImportConfig {
    Validator validator;
    SubsoilLicenceSearchStrategy searchStrategy;
    SubsoilLicenceMergeStrategy mergeStrategy;
    SubsoilLicenceService service;

    @Bean
    public Config<SubsoilLicenceDto, SubsoilLicence> subsoilLicenceImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                SubsoilLicence::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
