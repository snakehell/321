package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class ContractSearchCriteria {
    String username;
    String numberTemplate;
    UUID customerId;
    String customerCode;
    String customerNameTemplate;
    ContractType contractType;
    List<TradeDocumentType> tradeDocumentTypes;
    CargoType cargoType;
    Division division;
    LocalDate startDate;
    LocalDate endDate;
    boolean skipDeleted;
}
