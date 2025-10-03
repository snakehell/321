package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InventoryReportDto implements Serializable, Identifiable<UUID>, DocumentInfo {
    @EqualsAndHashCode.Include
    UUID id;
    ApprovalStatus approvalStatus;
    TransferStatus transferStatus;
    String number;
    LocalDate date;
    String transshipmentPointName;
    int numberOfPositions;
    boolean deleted;
    boolean selected;
    boolean hasExternalLinkedDocuments;

    public boolean canBeDeleted() {
        return !deleted && approvalStatus == ApprovalStatus.DRAFT;
    }
}
