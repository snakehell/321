package com.icicall.lukoil.superproject.common.web.materialtechnicalresourceclasses;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MaterialTechnicalResourceClassDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    int level;
    String parentCode;
    String sip;
    String comment;
}
