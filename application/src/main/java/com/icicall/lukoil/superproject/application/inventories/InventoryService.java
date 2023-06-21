package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryService {
    InventoriesReportQuery inventoriesReportQuery;

    public List<InventoryReportDto> getReports(@NonNull InventorySearchCriteria searchCriteria) {
        return inventoriesReportQuery.perform(searchCriteria);
    }
}
