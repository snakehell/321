package com.icicall.lukoil.superproject.common.customcargodeclarations;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.types.CustomDeclarationTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomCargoDeclarationDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String number;
    ContractDto contract;
    String countryCode;
    CounterpartyDto recipient;
    CounterpartyDto customer;
    String supplyCondition;
    SupplyDirectionDto supplyDirection;
    String supplyDirectionText;
    String externalNumber;
    CustomDeclarationTypeDto type;
    CounterpartyDto consignor;
    LocalDate registrationDate;
    ContractDto commissionContract;

    List<CustomCargoDeclarationPositionDto> positions;

    public CounterpartyDto getProducer() {
        return commissionContract == null
                ? consignor
                : commissionContract.getCustomer();
    }
}
