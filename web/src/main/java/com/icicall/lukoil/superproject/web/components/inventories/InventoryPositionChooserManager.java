package com.icicall.lukoil.superproject.web.components.inventories;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryPositionChooserManager {
    InventoryService inventoryService;

    public List<InventoryPositionDataDto> search(InventorySearchCriteria searchCriteria) {
        return inventoryService.getInventoryPositionsForChooser(searchCriteria);
    }
}
