package com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.Value;

/**
 * Фильтр актов перевалки по отгрузке.
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ShipmentFilter {
    /**
     * Код отгрузки (идентификатор позиции в ИСУ Переработка).
     */
    String shipmentCode;

    /**
     * Признак фильтрации актов только на первом плече транспортировки.
     */
    Boolean onlyFirstTransportLeg;

    public static ShipmentFilter with(@NonNull String shipmentCode, boolean onlyFirstTransportLeg) {
        return new ShipmentFilter(shipmentCode, onlyFirstTransportLeg);
    }

    public static ShipmentFilter with(@NonNull String shipmentCode) {
        return new ShipmentFilter(shipmentCode, null);
    }
}
