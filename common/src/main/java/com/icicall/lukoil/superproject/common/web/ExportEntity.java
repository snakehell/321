package com.icicall.lukoil.superproject.common.web;

import java.time.Instant;

public interface ExportEntity {
    String getEntityId();

    Instant getEntityIntegrationVersion();
}
