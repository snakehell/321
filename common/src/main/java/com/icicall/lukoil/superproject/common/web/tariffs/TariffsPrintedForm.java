package com.icicall.lukoil.superproject.common.web.tariffs;

import com.icicall.lukoil.superproject.common.web.enums.Unit;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Используется для отчета в РМ "Тарифы".
 */
@Value
@Builder
public class TariffsPrintedForm {

    /**
     * Код участка.
     */
    String code;

    /**
     * Дата начала.
     */
    Date startDate;

    /**
     * Тарифный участок.
     */
    String name;

    /**
     * Значение.
     */
    BigDecimal price;

    /**
     * Услуга.
     */
    String serviceName;

    /**
     * Владелец участка.
     */
    String serviceProvider;

    /**
     * Размерность.
     */
    Unit unit;

    /**
     * Валюта.
     */
    String currency;
}
