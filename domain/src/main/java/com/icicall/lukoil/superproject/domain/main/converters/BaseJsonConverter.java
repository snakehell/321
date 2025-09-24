package com.icicall.lukoil.superproject.domain.main.converters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.StringUtils;

public abstract class BaseJsonConverter<T> {
    private static final ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.findAndRegisterModules();
        MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    protected static ObjectMapper getMapper() {
        return MAPPER;
    }

    protected T convertToObject(String s) throws JsonProcessingException {
        if (StringUtils.hasText(s)) {
            return getMapper().readerFor(getObjectTypeReference())
                    .readValue(s);
        }
        return null;
    }

    protected String convertToString(T object) throws JsonProcessingException {
        if (object == null) {
            return null;
        }
        return getMapper().writeValueAsString(object);
    }

    protected abstract TypeReference<T> getObjectTypeReference();
}
