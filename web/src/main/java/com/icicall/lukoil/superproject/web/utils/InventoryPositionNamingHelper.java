package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryPositionNamingHelper {
    ResourceBundle applicationBundle;

    public String getFormattedData(InventoryPositionDataDto data) {
        return Optional.ofNullable(data)
                .map(d -> getFormattedData(d.getInventoryNumber(), d.getPositionNumber(), d.getInventoryDate()))
                .orElse(null);
    }

    public String getFormattedData(InventoryPositionDto position) {
        InventoryDto inventory = position.getInventory();

        if (inventory == null) {
            return null;
        }

        return getFormattedData(inventory.getNumber(), position.getNumber(), inventory.getDate());
    }

    public String getFormattedData(TransshipmentActPositionDto position) {
        if (position.getInventorySurplus() == null || position.getInventoryPositionSurplus() == null) {
            return null;
        }

        var inventory = position.getInventorySurplus();
        var inventoryPosition = position.getInventoryPositionSurplus();

        return getFormattedData(inventory.getNumber(), inventoryPosition.getNumber(), inventory.getDate());
    }

    private String getFormattedData(String inventoryNumber, String positionNumber, LocalDate inventoryDate) {
        return MessageFormat.format(applicationBundle.getString("inventoryActPositionLabel"),
                inventoryNumber,
                positionNumber,
                DateUtils.getDateFormatter(DatePattern.DEFAULT).format(inventoryDate));
    }
}
