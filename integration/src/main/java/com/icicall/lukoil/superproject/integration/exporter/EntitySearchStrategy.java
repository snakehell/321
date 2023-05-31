package com.icicall.lukoil.superproject.integration.exporter;

@FunctionalInterface
public interface EntitySearchStrategy<E, D> {

    E get(D object, ExportResult.Builder<D> exportResult);
}
