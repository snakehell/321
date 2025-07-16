package com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.utils.LocalizedNameProvider;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResourceNodeDto implements Serializable, Identifiable<UUID>, LocalizedNameProvider {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    String englishName;
    @EqualsAndHashCode.Include
    String code;
    UUID parentId;
    CargoType cargoType;
    boolean active;
    boolean productClass;
    boolean selectable;
    boolean availableForPlanning;

    public boolean isSelectableAndAvailableForPlanning() {
        return selectable && availableForPlanning;
    }
}
