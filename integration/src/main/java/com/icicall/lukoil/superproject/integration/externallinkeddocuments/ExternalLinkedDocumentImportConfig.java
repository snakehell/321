package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentHeadersService;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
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
public class ExternalLinkedDocumentImportConfig {

    Validator validator;
    ExternalLinkedDocumentsMergeStrategy mergeStrategy;
    ExternalLinkedDocumentsSearchStrategy searchStrategy;
    ExternalLinkedDocumentHeadersService service;

    @Bean
    public Config<ExternalLinkedDocumentsHeaderDto, ExternalLinkedDocumentHeader>
                externalLinkedDocumentImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                ExternalLinkedDocumentHeader::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
