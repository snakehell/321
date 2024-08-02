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
    Division excludeDivision;
    LocalDate startDate;
    LocalDate endDate;

    /**
     * Фильтрация позиций контракта в соответствии с КССС-кодом услуги.
     * Если соответствующих нет, то отображаются все позиции.
     */
    String preferredMtrCode;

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

    ContractVersion contractVersion;

    /**
     * Метод проверяет, можно ли создавать условие по датам при выборке контрактов.
     */
    public boolean canBeCreatedConditionByDate() {
        return onlyActive && startDate != null && endDate != null;
    }
}
