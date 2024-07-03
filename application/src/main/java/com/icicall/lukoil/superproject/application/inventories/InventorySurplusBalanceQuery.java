package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySurplusBalanceSearchCriteria;
import lombok.NonNull;

import java.util.Collection;

public interface InventorySurplusBalanceQuery {
    Collection<InventorySurplusBalanceDto> perform(@NonNull InventorySurplusBalanceSearchCriteria searchCriteria);
}
