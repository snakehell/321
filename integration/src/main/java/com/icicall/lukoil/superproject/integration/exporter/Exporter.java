package com.icicall.lukoil.superproject.integration.exporter;

import lombok.NonNull;

public interface Exporter {
    <E, ExportT, RequestT, ResponseT> ExportResult<ExportT> export(
            @NonNull ExportT exportObject, @NonNull ExportConfig<E, ExportT, RequestT, ResponseT> config);
}
