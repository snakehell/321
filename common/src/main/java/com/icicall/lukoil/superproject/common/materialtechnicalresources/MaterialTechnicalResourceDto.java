package com.icicall.lukoil.superproject.common.materialtechnicalresources;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResourceDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    String fullName;
    String englishName;
    String materialClassCode;
    String regulatoryDocument;
    boolean active;
}
