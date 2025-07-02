package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SettingSalesPlaceDto implements Serializable, Identifiable<UUID> {
    UUID id;
    SalesPlaceDirection direction;
    @EqualsAndHashCode.Include
    SalesPlaceDto salesPlace;
    @ToString.Exclude
    ProducerRouteNodeDto producerRouteNode;
    Integer sortNumber;
    boolean selected;
    PlannedOrderCommentDto comment;
}
