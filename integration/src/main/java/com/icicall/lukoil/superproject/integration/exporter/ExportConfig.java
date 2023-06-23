package com.icicall.lukoil.superproject.integration.exporter;

import lombok.Value;

@Value
public class ExportConfig<E, ExportT, RequestT, ResponseT> {

    EntitySearchStrategy<E, ExportT> entitySearchStrategy;
    EntityValidationStrategy<E> entityValidationStrategy;
    ConvertEntityToRequestDtoStrategy<E, RequestT> convertEntityToRequestDtoStrategy;
    ExportStrategy<RequestT, ResponseT> exportStrategy;
    ResponseHandleStrategy<E, ResponseT> responseHandleStrategy;
}
