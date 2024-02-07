package com.icicall.lukoil.superproject.common.tankertypes;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerSubTypeDto implements Serializable {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    boolean subSubTypeNullable;
    List<TankerSubSubTypeDto> subSubTypes;
}
