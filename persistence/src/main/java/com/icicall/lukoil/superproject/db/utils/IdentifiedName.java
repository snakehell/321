package com.icicall.lukoil.superproject.db.utils;

import lombok.experimental.FieldNameConstants;

import java.util.UUID;

@FieldNameConstants
public record IdentifiedName(UUID id, String name, String englishName) {}
