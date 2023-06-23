package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class InventorySearchCriteria {
    LocalDate sinceDate;
    LocalDate tillDate;
    String numberTemplate;
    RouteNodeDto transshipmentPoint;
    MaterialTechnicalResourceNodeDto mtrNode;
    ContractDto salesContract;
}
