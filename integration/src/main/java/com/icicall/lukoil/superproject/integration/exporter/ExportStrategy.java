package com.icicall.lukoil.superproject.integration.exporter;

@FunctionalInterface
public interface ExportStrategy<RequestT, ResponseT> {

    ResponseT export(RequestT requestDto, ExportResult.Builder exportResult);
}
