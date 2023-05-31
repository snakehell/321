package com.icicall.lukoil.superproject.integration.exporter;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DefaultExporterImpl implements Exporter {

    @Override
    public <E, ExportT, RequestT, ResponseT> ExportResult<ExportT> export(
            @NonNull ExportT exportObject, @NonNull ExportConfig<E, ExportT, RequestT, ResponseT> config) {
        try {
            return doExport(exportObject, config);
        } catch (Exception e) {
            return ExportResult.builder(exportObject)
                    .addError("Export error:", e)
                    .build();
        }
    }

    private <E, ExportT, RequestT, ResponseT> ExportResult<ExportT> doExport(
            ExportT exportObject, ExportConfig<E, ExportT, RequestT, ResponseT> config) {
        ExportResult.Builder<ExportT> exportResultBuilder = ExportResult.builder(exportObject);

        E entity = config.getEntitySearchStrategy()
                .get(exportObject, exportResultBuilder);
        if (exportResultBuilder.hasErrors() || exportResultBuilder.isExportSkipped()) {
            ExportResult<ExportT> exportResult = exportResultBuilder.build();
            log(exportResult, "Entity search");

            return exportResult;
        }

        config.getEntityValidationStrategy()
                .validate(entity, exportResultBuilder);
        if (exportResultBuilder.hasErrors() || exportResultBuilder.isExportSkipped()) {
            ExportResult<ExportT> exportResult = exportResultBuilder.build();
            log(exportResult, "Entity validation");

            return exportResult;
        }

        RequestT requestDto = config.getConvertEntityToRequestDtoStrategy()
                .convert(entity, exportResultBuilder);
        if (exportResultBuilder.hasErrors() || exportResultBuilder.isExportSkipped()) {
            ExportResult<ExportT> exportResult = exportResultBuilder.build();
            log(exportResult, "Convert entity to request dto");

            return exportResult;
        }

        ResponseT responseDto = config.getExportStrategy()
                .export(requestDto, exportResultBuilder);
        if (exportResultBuilder.hasErrors() || exportResultBuilder.isExportSkipped()) {
            ExportResult<ExportT> exportResult = exportResultBuilder.build();
            log(exportResult, "Export");

            return exportResult;
        }

        config.getResponseHandleStrategy()
                .handle(entity, responseDto, exportResultBuilder);
        if (exportResultBuilder.hasErrors()) {
            ExportResult<ExportT> exportResult = exportResultBuilder.build();
            log.error("Error on handle response: " + exportResult.getMessage());

            return exportResult;
        }

        return exportResultBuilder.hasErrors() || exportResultBuilder.isExportSkipped()
                ? exportResultBuilder.build()
                : exportResultBuilder.buildSuccess();
    }

    private <ExportT> void log(ExportResult<ExportT> exportResult, String step) {
        if (exportResult.hasErrors()) {
            log.error("Error on '{}': {}", step, exportResult.getMessage());
        }
        if (exportResult.isExportSkipped()) {
            log.warn("Export skipped after '{}': {}", step, exportResult.getMessage());
        }
    }
}
