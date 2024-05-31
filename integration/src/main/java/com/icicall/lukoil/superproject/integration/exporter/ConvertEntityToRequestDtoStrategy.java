package com.icicall.lukoil.superproject.integration.exporter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;

import java.util.Collection;
import java.util.Collections;

@FunctionalInterface
public interface ConvertEntityToRequestDtoStrategy<E, RequestT> {

    RequestT convert(E entity, ExportResult.Builder exportResult);

    //TODO: unmark as default after st transshipment acts cleanup
    default Collection<IntegrationRequestBody> convert(E entity, RequestT requestDto, ObjectMapper objectMapper)
            throws JsonProcessingException {
        return Collections.emptyList();
    }
}
