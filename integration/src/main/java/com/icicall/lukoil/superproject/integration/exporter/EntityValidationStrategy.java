package com.icicall.lukoil.superproject.integration.exporter;

public interface EntityValidationStrategy<E> {

    void validate(E entity, ExportResult.Builder exportResult);
}
