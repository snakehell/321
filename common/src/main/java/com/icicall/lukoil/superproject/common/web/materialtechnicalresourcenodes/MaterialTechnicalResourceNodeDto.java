package com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResourceNodeDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    @EqualsAndHashCode.Include
    String code;
    UUID parentId;
    boolean active;
    boolean productClass;
    boolean selectable;
}
