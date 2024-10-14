package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.EXTERNAL_LINKED_DOCUMENTS_QUEUE;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentsImporter {
    Config<ExternalLinkedDocumentsHeaderDto, ExternalLinkedDocumentHeader> importConfiguration;
    @com.icicall.ideal.integrator.importer.impl.Transactional
    Importer importer;

    @RabbitListener(queues = EXTERNAL_LINKED_DOCUMENTS_QUEUE)
    public void doImport(ExternalLinkedDocumentsHeaderDto externalLinkedDocument) {
        importer.importData(externalLinkedDocument, importConfiguration);
    }
}
