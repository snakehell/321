package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface InventoriesReportQuery {

    List<InventoryReportDto> perform(@NotNull InventorySearchCriteria searchCriteria);
}
