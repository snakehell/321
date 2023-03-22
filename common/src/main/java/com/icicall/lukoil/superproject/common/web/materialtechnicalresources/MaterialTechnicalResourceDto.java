package com.icicall.lukoil.superproject.common.web.materialtechnicalresources;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class MaterialTechnicalResourceDto implements Serializable {
    UUID id;
    String code;
    String name;
    String fullName;
    String englishName;
    String materialClassCode;
    String regulatoryDocument;
    boolean active;
}
