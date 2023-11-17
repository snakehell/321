package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.math.BigDecimal;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryPositionEditor {
    final InventoryPositionCopyStrategy copyStrategy;
    final UomService uomService;

    @Getter
    InventoryPositionDto position;

    @Getter
    @Setter
    BigDecimal quantityTon;

    @Getter
    boolean opened;

    public void close() {
        opened = false;
    }

    public void open() {
        opened = true;
    }

    public void prepare(@NonNull InventoryPositionDto position) {
        this.position = copyStrategy.copy(position);
        quantityTon = AmountUtils.getVolumeByUomKsssCode(position.getAmount(), KsssCodeConstants.Uom.TON);
    }

    public void save() {
        saveQuantityTon();

        position.getInventory()
                .getPositions()
                .remove(position);

        position.getInventory()
                .getPositions()
                .add(position);

        position.getInventory()
                .sortPositions();

        Ajax.oncomplete("closeInventoryPositionEditor()");
    }

    private void saveQuantityTon() {
        if (quantityTon != null) {
            UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
            AmountDto amount = AmountDto.builder()
                    .value(quantityTon)
                    .uom(uom)
                    .build();

            position.setAmount(amount);
        }
    }
}
