package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentImportConfig {
    DtoValidationStrategy<PostingDocumentDtoWrapper> validationStrategy;
    EntitySearchStrategy<PostingDocumentDtoWrapper, TransshipmentActsWrapper> searchStrategy;
    DtoMergeStrategy<PostingDocumentDtoWrapper, TransshipmentActsWrapper> mergeStrategy;
    EntitySaveStrategy<TransshipmentActsWrapper> entitySaveStrategy;

    @Bean
    public Config<PostingDocumentDtoWrapper, TransshipmentActsWrapper> postingDocumentImportConfiguration() {
        return new Config<>(validationStrategy,
                searchStrategy,
                TransshipmentActsWrapper::new,
                mergeStrategy,
                entitySaveStrategy);
    }
}
