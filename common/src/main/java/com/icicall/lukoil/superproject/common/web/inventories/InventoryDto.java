package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryDto implements Serializable, Identifiable<UUID>, ExportEntity {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    LocalDate date;
    RouteNodeDto transshipmentPoint;
    @Builder.Default
    ApprovalStatus approvalStatus = ApprovalStatus.DRAFT;
    Instant approvalStatusTimestamp;
    Instant lastChangeTimestamp;
    @Builder.Default
    List<InventoryPositionDto> positions = new ArrayList<>();

    @Override
    public String getEntityId() {
        return id == null
                ? null
                : String.valueOf(id);
    }

    @Override
    public Instant getEntityIntegrationVersion() {
        return approvalStatusTimestamp;
    }
}
