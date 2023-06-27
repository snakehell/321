package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryService {
    Inventories inventories;
    InventoriesReportQuery inventoriesReportQuery;
    RequestedEntitiesFindQuery<Inventory> requestedEntitiesFindQuery;
    InventoryMapper mapper;

    public List<InventoryReportDto> getReports(@NonNull InventorySearchCriteria searchCriteria) {
        return inventoriesReportQuery.perform(searchCriteria);
    }

    public InventoryDto get(@NonNull UUID id) {
        return mapper.mapToDto(inventories.get(id));
    }

    @Transactional
    public void save(InventoryDto inventoryDto) {
        inventories.add(mapper.mapToEntity(inventoryDto));
    }

    public Optional<Inventory> getRequestedEntity(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId)
                .stream()
                .findFirst();
    }
}
