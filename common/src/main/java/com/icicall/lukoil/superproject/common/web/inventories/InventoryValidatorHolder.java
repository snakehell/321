package com.icicall.lukoil.superproject.common.web.inventories;

import lombok.NonNull;
import lombok.Value;

import java.util.ResourceBundle;

@Value
public class InventoryValidatorHolder {
    @NonNull
    InventoryDto inventory;
    @NonNull
    ResourceBundle validationBundle;
}
