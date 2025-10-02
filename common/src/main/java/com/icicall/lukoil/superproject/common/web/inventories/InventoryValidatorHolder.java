package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import lombok.NonNull;
import lombok.Value;

import java.util.ResourceBundle;
import java.util.function.Function;

@Value
public class InventoryValidatorHolder {
    @NonNull
    InventoryDto inventory;
    @NonNull
    ResourceBundle validationBundle;
    @NonNull
    Function<DocumentInfo, String> documentInfoConverter;
}
