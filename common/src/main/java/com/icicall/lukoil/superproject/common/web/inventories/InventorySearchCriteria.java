package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class InventorySearchCriteria {
    LocalDate sinceDate;
    LocalDate tillDate;
    LocalDate dateAfter;
    LocalDate dateBefore;
    String numberTemplate;
    UUID transshipmentPointId;
    String transshipmentPointTemplate;
    UUID materialTechnicalResourceId;
    String materialTechnicalResourceTemplate;
    UUID salesContractId;
    List<TransferStatus> transferStatuses;
    Boolean shortageIndicator;
    boolean showDeleted;
    String username;
    boolean restricted;
    Collection<UUID> positionIds;
    ApprovalStatus approvalStatus;
    Collection<UUID> previousActPositionIds;
}
