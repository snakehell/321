package com.icicall.lukoil.superproject.integration.exporter;

public interface ResponseHandleStrategy<E, ResponseT> {

    void handle(E entity, ResponseT response, ExportResult.Builder exportResult);
}
