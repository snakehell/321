package com.icicall.lukoil.superproject.common.web.downloadreports.refineryshipmentsbalance;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel отчет из РМ "Баланс отгрузок НПЗ".
 */
@Value
@Builder
public class RefineryShipmentsBalancePrintedForm {
    /**
     * Дата с.
     */
    String sinceDate;

    /**
     * Дата по.
     */
    String tillDate;

    /**
     * Дата баланса.
     */
    String balanceDate;

    /**
     * Список производителей.
     */
    @Builder.Default
    List<Producer> producers = new ArrayList<>();

    @Value
    public static class Producer {
        /**
         * Производитель.
         */
        String name;

        /**
         * Строки с данными по определенному производителю.
         * Одна строка равна сумме позиций коносамента/сумме неотгруженных
         * и частично отгруженных актов приема/сумме первичных отгрузок не принятых.
         */
        List<ProducerDetail> details;
    }

    @Value
    @Builder
    public static class ProducerDetail {
        /**
         * Пункт перевалки.
         */
        String transshipmentPoint;

        /**
         * Нахождение товара.
         */
        String productLocation;

        /**
         * Дата коносамента.
         */
        String blDate;

        /**
         * Номер коносамента.
         */
        String blNumber;

        /**
         * Кол-во, т.
         */
        BigDecimal quantity;

        /**
         * Кол-во вагонов, шт.
         */
        Integer numberOfWagons;

        /**
         * Контракт.
         */
        String contract;

        /**
         * Продукт.
         */
        String product;

        @SuppressWarnings("unused")
        public String getFullBlNumber() {
            if (blDate != null) {
                return blNumber + " (" + blDate + ")";
            }

            return null;
        }
    }
}
