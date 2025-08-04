package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_POSTING_DOCUMENTS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_POSTING_DOCUMENTS)
public class PostingDocumentImporter {

    Config<PostingDocumentDto, TransshipmentAct> importConfiguration;

    @Monitored
    Importer importer;

    @RabbitListener(queues = RabbitConfig.POSTING_DOCUMENTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(PostingDocumentDto dto) {
        importer.importData(dto, importConfiguration);
    }
}
