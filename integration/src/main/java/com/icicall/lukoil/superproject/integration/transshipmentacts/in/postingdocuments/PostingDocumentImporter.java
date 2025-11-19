package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.lukoil.superproject.integration.config.RabbitConfig;
import com.icicall.lukoil.superproject.integration.monitoring.ImportStatusHandler;
import com.icicall.lukoil.superproject.integration.monitoring.MonitoringService;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSetting;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ImportSettingUtils;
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
public class PostingDocumentImporter {
    PostingDocumentImportService postingDocumentImportService;
    MonitoringService monitoringService;

    @Qualifier("postingDocumentsImportSettings")
    Collection<ImportSetting> importSettings;

    @RabbitListener(queues = RabbitConfig.POSTING_DOCUMENTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(PostingDocumentDto dto) {
        ImportSetting importSetting = ImportSettingUtils.findAppropriateImportSetting(importSettings, dto)
                .orElse(null);
        PostingDocumentDtoWrapper wrappedDto = new PostingDocumentDtoWrapper(dto, importSetting);

        monitoringService.process(dto,
                SUPER_POSTING_DOCUMENTS,
                () -> ImportStatusHandler.handle(postingDocumentImportService.importData(wrappedDto)));
    }
}
