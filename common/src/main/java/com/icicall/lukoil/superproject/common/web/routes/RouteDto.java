package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RouteDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String name;
    String code;
    CargoType cargoType;
    boolean active;
    Instant lastChangeTimestamp;
    @Builder.Default
    List<RouteSectionDto> routeSections = new ArrayList<>();
    boolean selected;

    //TODO: refactor or replace
    public boolean isManual() {
        return StringUtils.isBlank(code);
    }
}
