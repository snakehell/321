package com.icicall.lukoil.superproject.integration.importer;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.api.Importer;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.integration.monitoring.ImportStatusHandler;
import com.icicall.lukoil.superproject.integration.monitoring.IntegrationDataFlowCode;
import com.icicall.lukoil.superproject.integration.monitoring.MonitoringService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MonitoredImporter implements Importer {
    Importer importer;
    MonitoringService monitoringService;
    IntegrationDataFlowCode integrationDataFlowCode;

    @Override
    public <D, E> Status<E> importData(D dto, Config<D, E> config) {
        Status<E> status = importer.importData(dto, config);

        monitoringService.process(dto, integrationDataFlowCode, () -> ImportStatusHandler.handle(status));
        return status;
    }
}
