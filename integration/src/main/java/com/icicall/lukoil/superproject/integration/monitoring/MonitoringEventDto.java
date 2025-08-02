package com.icicall.lukoil.superproject.integration.monitoring;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class MonitoringEventDto {

    Type type;
    IntegrationDataFlowCode dataFlowCode;
    Status status;
    Instant timestamp;
    String message;
    Integer numberOfRecords;
    String details;

    public enum Type {
        INTEGRATION
    }

    public enum Status {
        SUCCESS,
        FAILURE,
        SKIPPED
    }
}
