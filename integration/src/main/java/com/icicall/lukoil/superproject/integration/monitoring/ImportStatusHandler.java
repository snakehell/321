package com.icicall.lukoil.superproject.integration.monitoring;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.integration.utils.StatusUtils;
import org.springframework.stereotype.Component;

@Component
public class ImportStatusHandler {

    public ImportStatusResult handle(Status<?> status) {
        if (status.hasErrors()) {
            return ImportStatusResult.buildFailure(StatusUtils.getErrorString(status));
        } else {
            return ImportStatusResult.buildSuccess();
        }
    }
}
