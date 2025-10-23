package com.icicall.lukoil.superproject.common.web.cargoflows;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

/**
 * Используется для проверки условий доступных грузопотоков.
 */
@Value
@Builder
public class CargoFlowRestriction {
    Market market;
    CargoType cargoType;
    UUID businessOperationId;
    /**
     * Используется для проверки условий ограничений пользователя в соответствии с грузопотоками.
     */
    String username;
}
