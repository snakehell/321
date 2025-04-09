package com.icicall.lukoil.superproject.common.web.inventories;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryPositionDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    @ToString.Exclude
    InventoryDto inventory;
    String number;
    MaterialTechnicalResourceNodeDto material;
    CounterpartyDto refinery;
    ContractDto salesContract;
    AmountDto amount;
    boolean shortage;
    CounterpartyDto resourceOwner;
    boolean deleted;
    boolean recentlyAdded;
    boolean recentlyDeleted;

    @Builder.Default
    List<ShortageAllocationDto> shortageAllocations = new ArrayList<>();
}
