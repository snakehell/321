package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_POSTING_DOCUMENTS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@IntegrationDataFlow(SUPER_POSTING_DOCUMENTS)
@Slf4j
public class PostingDocumentImporter {
    @Monitored
    final Importer importer;

    @RabbitListener(queues = RabbitConfig.POSTING_DOCUMENTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(PostingDocumentDto dto) {
        log.debug(String.valueOf(dto));
    }
}
