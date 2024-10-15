package com.icicall.lukoil.superproject.common.web.downloadreports.linkedplanbatches;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.MONTH_YEAR_WITH_DOT;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.getDateFormatter;

/**
 * Excel отчет из РМ "Связанные партии".
 */
@Value
public class LinkedPlanBatchesPrintedForm {

    /**
     * Агентский период с.
     */
    YearMonth since;

    /**
     * Агентский период по.
     */
    YearMonth till;

    /**
     * Данные плановых партий и связанных с ними актов.
     */
    List<PlanBatchData> planBatches;

    @SuppressWarnings("unused")
    public String getFormattedSincePeriod() {
        DateTimeFormatter dateTimeFormatter = getDateFormatter(MONTH_YEAR_WITH_DOT);

        return dateTimeFormatter.format(since);
    }

    @SuppressWarnings("unused")
    public String getFormattedTillPeriod() {
        DateTimeFormatter dateTimeFormatter = getDateFormatter(MONTH_YEAR_WITH_DOT);

        return dateTimeFormatter.format(till);
    }

    public boolean unknownServicesFound() {
        return planBatches.stream()
                .anyMatch(p -> p.getUnknownServices() != null && !p.getUnknownServices().isEmpty());
    }

    @Value
    @Builder
    public static class PlanBatchData {

        /**
         * Номер агентской партии.
         */
        Integer agentNumber;

        /**
         * Номер партии хранения.
         */
        Integer commissionNumber;

        /**
         * Направление агентской партии.
         */
        String agentSalesPlaceName;

        /**
         * Направление партии хранения.
         */
        String commissionSalesPlaceName;

        /**
         * Производитель.
         */
        String producerName;

        /**
         * Танкер.
         */
        String agentActTanker;

        /**
         * Дата агентской отгрузки.
         */
        Date agentActDate;

        /**
         * Брутто агентской отгрузки.
         */
        BigDecimal agentActGrossVolume;

        /**
         * Нетто агентской отгрузки.
         */
        BigDecimal agentActNetVolume;

        /**
         * Нетто2 агентской отгрузки.
         */
        BigDecimal agentActNetGostVolume;

        /**
         * Номер маршрутного поручения.
         */
        String routeTelegramNumber;

        /**
         * Номер зарплатного поручения.
         */
        String paymentAssignmentNumber;

        /**
         * Маршрут.
         */
        String route;

        /**
         * Стоимость транспортировки.
         */
        BigDecimal transportationCost;

        /**
         * Стоимость диспетчеризации.
         */
        BigDecimal dispatchingCost;

        /**
         * Номер ПД хранения.
         */
        String commissionActNumber;

        /**
         * Дата отгрузки хранения.
         */
        Date commissionActDate;

        /**
         * Брутто хранения.
         */
        BigDecimal commissionActGrossVolume;

        /**
         * Нетто хранения отгрузки.
         */
        BigDecimal commissionActNetVolume;

        /**
         * Нетто2 хранения  отгрузки.
         */
        BigDecimal commissionActNetGostVolume;

        /**
         * Номер временной ГТД.
         */
        String temporaryCcdNumber;

        /**
         * Дата регистрации BГТД.
         */
        LocalDate temporaryCcdDate;

        /**
         * Стоимость транспортировки (EUR).
         */
        BigDecimal euroCost;

        /**
         * КССС коды услуг, которые не включены в проверку для учета услуг в отчете.
         */
        List<String> unknownServices;

        @SuppressWarnings("unused")
        public String getTemporaryCcdFormattedDate() {
            DateTimeFormatter dateTimeFormatter = getDateFormatter();

            return temporaryCcdDate != null
                    ? dateTimeFormatter.format(temporaryCcdDate)
                    : "";
        }
    }
}
