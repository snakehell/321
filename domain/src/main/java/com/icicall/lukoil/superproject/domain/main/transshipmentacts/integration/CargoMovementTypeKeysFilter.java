package com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration;

import lombok.Value;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Фильтр по Кодам типа перемещения.
 */
@Value
public class CargoMovementTypeKeysFilter {
    /**
     * Фильтр основной записи.
     */
    @NotNull
    CargoMovementTypeKeyFilter main;
    /**
     * Фильтры записей актов предыдущего плеча.
     */
    List<CargoMovementTypeKeyFilter> previousStage;

    @Value
    public static class CargoMovementTypeKeyFilter {
        /**
         * Фильтр по Коду типа перемещения.
         */
        @NotBlank
        String code;
        /**
         * Фильтр по обязательности заполнения поля Номер документа приема.
         */
        boolean acceptanceTransportNumberRequired;
    }
}
