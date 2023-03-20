package com.icicall.lukoil.superproject.common.materialtechnicalresourceclasses;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResourceClassDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    int level;
    String parentCode;
    String sip;
    String comment;
}
