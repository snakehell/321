package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.icicall.lukoil.superproject.integration.config.RabbitConfig.EXTERNAL_LINKED_DOCUMENTS_QUEUE;
import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_EXTERNAL_LINKED_DOCUMENTS;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_EXTERNAL_LINKED_DOCUMENTS)
public class ExternalLinkedDocumentsImporter {
    Config<ExternalLinkedDocumentsHeaderDto, ExternalLinkedDocumentHeader> importConfiguration;

    @Monitored
    Importer importer;

    @RabbitListener(queues = EXTERNAL_LINKED_DOCUMENTS_QUEUE)
    public void doImport(ExternalLinkedDocumentsHeaderDto externalLinkedDocument) {
        importer.importData(externalLinkedDocument, importConfiguration);
    }
}
