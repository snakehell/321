package com.icicall.lukoil.superproject.common.web.buyerrequirements;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BuyerRequirementDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();
    String name;
    String requirementText;
    boolean active;
}
