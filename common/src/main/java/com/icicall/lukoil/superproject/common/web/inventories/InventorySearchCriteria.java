package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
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
    String numberTemplate;
    RouteNodeDto transshipmentPoint;
    String transshipmentPointTemplate;
    MaterialTechnicalResourceNodeDto mtrNode;
    String mtrNodeTemplate;
    ContractDto salesContract;
    List<TransferStatus> transferStatuses;
    Boolean shortageIndicator;
    boolean showDeleted;
    String username;
    Collection<UUID> positionIds;
    ApprovalStatus approvalStatus;
}
