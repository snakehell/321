package com.icicall.lukoil.superproject.integration.monitoring;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ImportStatusResult {

    MonitoringEventDto.Status monitoringEventStatus;
    String message;

    public static ImportStatusResult buildSuccess(String message) {
        return new ImportStatusResult(MonitoringEventDto.Status.SUCCESS, message);
    }

    public static ImportStatusResult buildSkipped(String message) {
        return new ImportStatusResult(MonitoringEventDto.Status.SKIPPED, message);
    }

    public static ImportStatusResult buildFailure(String message) {
        return new ImportStatusResult(MonitoringEventDto.Status.FAILURE, message);
    }
}
