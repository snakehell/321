package com.icicall.lukoil.superproject.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

public class MapperUtils {
    public static UUID generateId() {
        return UUID.randomUUID();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class MethodReferences {
        public static final String GENERATE_ID = "java(com.icicall.lukoil.superproject.common.utils."
                + "MapperUtils.generateId())";
    }
}
