package com.icicall.lukoil.superproject.common.web.downloadreports.tankershipments;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Класс содержащий одномерные (несгруппированные) данные, необходимые
 * для формирования отчета {@link TankerShipmentsPrintedForm}.
 */
@Value
@Builder
public class TankerShipmentFlatRow {

    /**
     * Терминал.
     */
    String terminal;

    /**
     * Завод отгрузки.
     */
    String refinery;

    /**
     * Материал.
     */
    String material;

    /**
     * Контракт.
     */
    String contract;

    /**
     * Первый день месяца.
     */
    Date firstMonthDay;

    /**
     * Отгружено.
     */
    BigDecimal shipped;
}
