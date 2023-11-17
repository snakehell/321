package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.UUID;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryEditor implements EditorController<InventoryDto> {
    final InventoryService inventoryService;
    final CounterpartyService counterpartyService;

    @Getter
    InventoryDto inventory;

    @Override
    public void prepare(InventoryDto inventory) {
        inventory.sortPositions();
        this.inventory = inventory;
    }

    @Override
    public void save() {
        inventoryService.save(inventory);
    }

    public BigDecimal getPositionQuantity(InventoryPositionDto position) {
        return AmountUtils.getVolumeByUomKsssCode(position.getAmount(), KsssCodeConstants.Uom.TON);
    }

    public InventoryPositionDto createPosition() {
        CounterpartyDto resourceOwner =
                counterpartyService.getByCode(KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);

        return InventoryPositionDto.builder()
                .id(UUID.randomUUID())
                .inventory(inventory)
                .resourceOwner(resourceOwner)
                .build();
    }

    public void removePosition(InventoryPositionDto position) {
        if (inventory.getId() == null) {
            inventory.getPositions().remove(position);
            return;
        }

        position.setDeleted(true);
    }
}
