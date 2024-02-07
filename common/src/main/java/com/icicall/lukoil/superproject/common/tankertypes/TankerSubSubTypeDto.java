package com.icicall.lukoil.superproject.common.tankertypes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerSubSubTypeDto implements Serializable {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
}
