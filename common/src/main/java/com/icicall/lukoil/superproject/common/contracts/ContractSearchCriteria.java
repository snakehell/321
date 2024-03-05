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
    UUID salesPlaceId;
    String customerCode;
    String customerNameTemplate;
    ContractType contractType;
    List<TradeDocumentType> tradeDocumentTypes;
    CargoType cargoType;
    Division division;
    LocalDate startDate;
    LocalDate endDate;

    /**
     * Признак, который игнорирует удаленные позиции контрактов.
     */
    boolean skipDeleted;

    boolean searchBySupplyDirection;

    /**
     * Поле влияет на построения условия по периодам действия контрактов,
     * если это поле {@code true}, то запрос пропустит условие по периоду действия контрактов.
     */
    boolean onlyActive;

    /**
     * Признак, указывающий на необходимость поиска контракта с последним номером доп. соглашения.
     */
    boolean displayLatestAgreement;

    /**
     * Метод проверяет, можно ли создавать условие по датам при выборке контрактов.
     */
    public boolean canBeCreatedConditionByDate() {
        return onlyActive && startDate != null && endDate != null;
    }
}
