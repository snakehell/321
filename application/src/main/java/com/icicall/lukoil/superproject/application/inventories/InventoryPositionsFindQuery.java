package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface InventoryPositionsFindQuery {
    List<InventoryPositionDataDto> perform(@NonNull InventorySearchCriteria searchCriteria);
}
