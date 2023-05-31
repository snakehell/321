package com.icicall.lukoil.superproject.integration.exporter;

@FunctionalInterface
public interface ConvertEntityToRequestDtoStrategy<E, RequestT> {

    RequestT convert(E entity, ExportResult.Builder exportResult);
}
