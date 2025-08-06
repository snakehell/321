package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.DtoValidationStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentImportConfig {
    DtoValidationStrategy<PostingDocumentDto> dtoValidationStrategy;
    EntitySearchStrategy<PostingDocumentDto, TransshipmentAct> searchStrategy;
    DtoMergeStrategy<PostingDocumentDto, TransshipmentAct> mergeStrategy;
    EntitySaveStrategy<TransshipmentAct> entitySaveStrategy;

    @Bean
    public Config<PostingDocumentDto, TransshipmentAct> postingDocumentImportConfiguration() {
        return new Config<>(dtoValidationStrategy,
                searchStrategy,
                TransshipmentAct::new,
                mergeStrategy,
                entitySaveStrategy);
    }
}
