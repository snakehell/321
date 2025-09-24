package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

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

import static com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode.SUPER_LOADING_ACTS;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@IntegrationDataFlow(SUPER_LOADING_ACTS)
public class LoadingActImporter {
    Config<LoadingActDtoWrapper, TransshipmentActsWrapper> importConfiguration;

    @Qualifier("loadingActsImportSettings")
    Collection<ImportSetting> importSettings;

    @Monitored
    Importer importer;

    @RabbitListener(queues = RabbitConfig.LOADING_ACTS_QUEUE, exclusive = true, concurrency = "1")
    public void doImport(LoadingActDto dto) {
        ImportSetting importSetting = ImportSettingUtils.findAppropriateImportSetting(importSettings, dto)
                .orElse(null);
        importer.importData(new LoadingActDtoWrapper(dto, importSetting), importConfiguration);
    }
}
