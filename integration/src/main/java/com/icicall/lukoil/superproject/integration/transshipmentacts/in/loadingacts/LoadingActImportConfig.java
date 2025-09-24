package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActImportConfig {
    DtoValidationStrategy<LoadingActDtoWrapper> validationStrategy;
    EntitySearchStrategy<LoadingActDtoWrapper, TransshipmentActsWrapper> searchStrategy;
    DtoMergeStrategy<LoadingActDtoWrapper, TransshipmentActsWrapper> mergeStrategy;
    EntitySaveStrategy<TransshipmentActsWrapper> entitySaveStrategy;

    @Bean
    public Config<LoadingActDtoWrapper, TransshipmentActsWrapper> loadingActImportConfiguration() {
        return new Config<>(validationStrategy,
                searchStrategy,
                () -> null,
                mergeStrategy,
                entitySaveStrategy);
    }
}
