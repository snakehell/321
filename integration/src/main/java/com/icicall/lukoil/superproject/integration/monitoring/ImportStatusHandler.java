package com.icicall.lukoil.superproject.integration.monitoring;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.integration.utils.StatusUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ImportStatusHandler {

    public static ImportStatusResult handle(Status<?> status) {
        if (StatusUtils.isImportSkipped(status)) {
            return ImportStatusResult.buildSkipped(StatusUtils.buildImportSkippedMessage(status));
        } else if (status.hasErrors()) {
            return ImportStatusResult.buildFailure(StatusUtils.buildImportStatusMessage(status));
        } else {
            return ImportStatusResult.buildSuccess(StatusUtils.buildImportStatusMessage(status));
        }
    }
}
