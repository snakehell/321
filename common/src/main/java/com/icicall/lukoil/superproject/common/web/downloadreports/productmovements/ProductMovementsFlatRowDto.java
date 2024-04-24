package com.icicall.lukoil.superproject.common.web.downloadreports.productmovements;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

/**
 * Класс содержащий одномерные (несгруппированные) данные, необходимые
 * для формирования отчета {@link ProductMovementsPrintedForm}.
 */
@Value
@Builder
public class ProductMovementsFlatRowDto {
    /**
     * Id Позиции танкерной номинации.
     */
    UUID tankerloadPositionId;

    /**
     * Продукт.
     */
    String product;

    /**
     * Контракт.
     */
    String contract;

    /**
     * Порт.
     */
    String port;

    /**
     * Станция отгрузки.
     */
    String dispatchStation;

    /**
     * План на месяц.
     */
    BigDecimal monthPlan;

    /**
     * Начальная дата интервала погрузки (Согласованной позиции).
     */
    LocalDate shippingDateSince;

    /**
     * Конечная дата интервала погрузки (Согласованной позиции).
     */
    LocalDate shippingDateTill;

    /**
     * Фактическая дата отгрузки.
     */
    Date actualLoadingDate;

    /**
     * Танкерная партия.
     */
    BigDecimal tankerShipment;

    /**
     * Танкер.
     */
    String tanker;

    /**
     * Номер коносамента.
     */
    String blNumber;
}
