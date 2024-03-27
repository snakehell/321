package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.Value;

import java.time.Instant;

@Value
public class PlanBatchExportDto implements ExportEntity {
    Integer id;
    Instant integrationVersion;
    ReadinessStatus readinessStatus;
    TransferStatus transferStatus;

    @Override
    public String getEntityId() {
        return id.toString();
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return integrationVersion;
    }
}
