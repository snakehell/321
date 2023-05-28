package com.icicall.lukoil.superproject.common.web.routes;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RouteSectionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    Integer ordinal;
    TariffSectionDto tariffSection;
}
