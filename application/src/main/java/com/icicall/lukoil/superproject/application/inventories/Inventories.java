package com.icicall.lukoil.superproject.application.inventories;

import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import lombok.NonNull;

import java.util.UUID;

public interface Inventories {

    Inventory get(@NonNull UUID id);

    Inventory add(Inventory inventory);
}
