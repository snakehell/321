package com.icicall.lukoil.superproject.common.web.signingconditions;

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
public class SigningConditionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    @Builder.Default
    UUID id = UUID.randomUUID();
    String name;
    @Builder.Default
    boolean active = true;
}
