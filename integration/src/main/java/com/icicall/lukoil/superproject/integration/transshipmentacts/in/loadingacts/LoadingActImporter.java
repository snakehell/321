package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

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

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_LOADING_ACTS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingActImporter {
    LoadingActImportService loadingActImportService;
    MonitoringService monitoringService;
    @Qualifier("loadingActsImportSettings")
    Collection<ImportSetting> importSettings;

    @RabbitListener(queues = RabbitConfig.LOADING_ACTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(LoadingActDto dto) {
        ImportSetting importSetting = ImportSettingUtils.findAppropriateImportSetting(importSettings, dto)
                .orElse(null);
        LoadingActDtoWrapper wrappedDto = new LoadingActDtoWrapper(dto, importSetting);

        monitoringService.process(dto,
                SUPER_LOADING_ACTS,
                () -> ImportStatusHandler.handle(loadingActImportService.importData(wrappedDto)));
    }
}
