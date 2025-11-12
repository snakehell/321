package com.icicall.lukoil.superproject.common.web.supplydirections;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SupplyDirectionDto implements Serializable, Identifiable<UUID>, LocalizedNameProvider {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    String name;
    String englishName;
    boolean active;
}
