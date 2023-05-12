package com.icicall.lukoil.superproject.common.web.supplydirections;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
@Builder
public class SupplyDirectionDto implements Serializable, Identifiable<UUID> {
    UUID id;
    String code;
    String name;
    String englishName;
    boolean active;
}
