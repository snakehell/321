package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.importer.IntegrationDataFlow;
import com.icicall.lukoil.superproject.integration.importer.Monitored;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSetting;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSettingUtils;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Collection;

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_POSTING_DOCUMENTS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_POSTING_DOCUMENTS)
public class PostingDocumentImporter {
    Config<PostingDocumentDtoWrapper, TransshipmentActsWrapper> importConfiguration;

    @Qualifier("postingDocumentsImportSettings")
    Collection<ImportSetting> importSettings;

    @Monitored
    Importer importer;

    @RabbitListener(queues = RabbitConfig.POSTING_DOCUMENTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(PostingDocumentDto dto) {
        ImportSetting importSetting = ImportSettingUtils.findAppropriateImportSetting(importSettings, dto)
                .orElse(null);
        importer.importData(new PostingDocumentDtoWrapper(dto, importSetting), importConfiguration);
    }
}
