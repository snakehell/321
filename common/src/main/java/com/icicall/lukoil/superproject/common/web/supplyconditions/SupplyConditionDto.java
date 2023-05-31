package com.icicall.lukoil.superproject.common.web.supplyconditions;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SupplyConditionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    String description;
    boolean active;
}
