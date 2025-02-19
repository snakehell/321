package com.icicall.lukoil.superproject.common.web.downloadreports.productmovements;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.Builder;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.DEFAULT_WITH_TIME_AND_ZONE;

/**
 * Excel отчет из РМ "Движение товаров".
 */
@Value
@Builder
public class ProductMovementsPrintedForm {
    /**
     * Отчетный месяц.
     *
     * <p>Используется как в отчете, так и в названии файла отчета.
     */
    Date month;

    /**
     * Время создания отчета.
     *
     * <p>Используется как в отчете, так и в названии файла отчета.
     */
    @Builder.Default
    LocalDateTime creationTime = LocalDateTime.now();

    /**
     * Список данных по портам.
     */
    @Builder.Default
    List<Port> ports = new ArrayList<>();

    /**
     * Формирует время создания отчета для титульной надписи над таблицей отчета.
     *
     * @return Строковое значение времени создания отчета по заданному шаблону.
     */
    @SuppressWarnings("unused")
    public String getCreationTimeTitle() {
        return DateUtils.getDateFormatter(DEFAULT_WITH_TIME_AND_ZONE)
                .format(creationTime.atZone(ZoneId.systemDefault()));
    }

    /**
     * Данные, сгруппированные по порту.
     */
    @Value
    public static class Port {
        /**
         * Наименование порта.
         */
        String name;

        /**
         * Список данных, сгруппированных по продуктам.
         */
        List<Product> products;
    }

    /**
     * Данные, сгруппированные по продукту.
     */
    @Value
    public static class Product {
        /**
         * Наименование Продукта.
         */
        String name;

        /**
         * Позиции продукта. Список данных, сгруппированных по контракту и станции отгрузки.
         */
        List<ProductPosition> positions;
    }

    /**
     * Позиция продукта.
     * Данные, сгруппированные по контракту и станции отгрузки.
     */
    @Value
    @Builder
    public static class ProductPosition {
        /**
         * Контракт.
         */
        String contract;

        /**
         * Станция отгрузки.
         */
        String dispatchStation;

        /**
         * План на месяц, т.
         */
        @NonFinal
        @Setter
        @Builder.Default
        BigDecimal monthPlan = BigDecimal.ZERO;

        /**
         * Строки данных в позиции продукта.
         */
        List<ProductPositionRow> rows;
    }

    /**
     * Строка данных позиции продукта.
     */
    @Value
    @Builder
    public static class ProductPositionRow {
        /**
         * Индикатор первой строки в списке. Используется для отображения основных полей
         * в первой строке среди строк позиции продукта.
         */
        @Setter
        @NonFinal
        @Builder.Default
        boolean firstRow = false;

        /**
         * Позиция танкерной номинации. Используется для расчета {@link ProductPosition#monthPlan плана на месяц}.
         */
        UUID tankerloadPositionId;

        /**
         * Начальная дата интервала погрузки.
         *
         * <p>Участвует в формировании значения "Согласованная позиция"
         * {@link ProductPositionRow#getShippingDateInterval()}.
         */
        LocalDate shippingDateSince;

        /**
         * Конечная дата интервала погрузки (Согласованной позиции).
         *
         * <p>Участвует в формировании значения "Согласованная позиция"
         * {@link ProductPositionRow#getShippingDateInterval()}.
         */
        LocalDate shippingDateTill;

        /**
         * Фактическая дата отгрузки.
         */
        Date actualLoadingDate;

        /**
         * Танкерная партия, т.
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

        /**
         * Формирует значение "Согласованная позиция" на основе
         * {@link ProductPositionRow#shippingDateSince начальной} и
         * {@link ProductPositionRow#shippingDateTill конечной} дат интервалов погрузки.
         *
         * @return строковое значение согласованной позиции
         */
        @SuppressWarnings("unused")
        public String getShippingDateInterval() {
            return DateUtils.getDateInterval(shippingDateSince, shippingDateTill, true);
        }
    }
}
