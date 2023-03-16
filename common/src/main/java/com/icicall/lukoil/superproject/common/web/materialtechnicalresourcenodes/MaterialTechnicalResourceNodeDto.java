package com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class MaterialTechnicalResourceNodeDto implements Serializable {
    UUID id;
    String name;
    String code;
    UUID parentId;
    boolean active;
    boolean productClass;
}
