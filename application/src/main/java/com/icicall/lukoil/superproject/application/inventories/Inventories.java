package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.domain.main.inventories.InventoryPosition;
import lombok.NonNull;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface Inventories {

    Inventory get(@NonNull UUID id);

    Collection<Inventory> getInventories(@NotNull InventorySearchCriteria searchCriteria);

    List<DocumentInfo> getDocumentInfo(@NotNull InventorySearchCriteria searchCriteria);

    InventoryPosition getPosition(@NonNull UUID id);

    Inventory add(Inventory inventory);

    InventoryPosition add(InventoryPosition inventoryPosition);

    Optional<Inventory> findInventoryBy(@NonNull String positionId);

    void remove(@NonNull Inventory inventory);

    Collection<InventoryPositionDataDto> getDeletedInventoryPositions(@NonNull Collection<UUID> ids);
}
