package com.icicall.lukoil.superproject.domain.main.converters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;

public class BaseJsonConverter {
    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.findAndRegisterModules();
        MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    protected static ObjectMapper getMapper() {
        return MAPPER;
    }
}
