package com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;

/**
 * Excel отчет из РМ "Трубные поставки нефти".
 */
@Value
public class PipeOilSuppliesPrintedForm {

    /**
     * Месяц поставки с.
     */
    YearMonth since;

    /**
     * Месяц поставки по.
     */
    YearMonth till;

    /**
     * Плановые партии отчета.
     */
    List<PlanBatchItem> planBatchItems;

    @SuppressWarnings("unused")
    public String getFormattedSincePeriod() {
        return StringUtils.capitalize(convertToNominativeCase(since));
    }

    @SuppressWarnings("unused")
    public String getFormattedTillPeriod() {
        return StringUtils.capitalize(convertToNominativeCase(till));
    }

    @Value
    @Builder
    public static class PlanBatchItem {
        /**
         * Месяц поставки.
         */
        YearMonth shippingPeriod;

        /**
         * Район сбыта.
         */
        String salesPlaceName;

        /**
         * Производитель.
         */
        String producerName;

        /**
         * Масса нетто, т.
         */
        BigDecimal volumeTon;

        /**
         * Контракт сбытовой/агентский.
         */
        String salesContractFullNumber;

        /**
         * Договор комиссии/закупки.
         */
        String purchaseContractFullNumber;

        /**
         * Номер ЗП.
         */
        String paymentAssignmentNumber;
        /**
         * Номер МП.
         */
        String routeTelegramNumber;

        /**
         * Масса нетто на голове, т.
         */
        BigDecimal quantityIn;

        /**
         * Масса нетто на хвосте, т.
         */
        BigDecimal quantityOut;

        /**
         * Пункт отправления.
         */
        String departurePointName;

        /**
         * Тип партии.
         */
        PlanBatchType planBatchType;

        /**
         * Покупатель.
         */
        String customerName;

        /**
         * Укрупненное направление.
         */
        String enlargedDirectionName;

        /**
         * Маршрут.
         */
        String route;

        /**
         * Лицензионные участки.
         */
        String licenseAreaNames;

        /**
         * Номер заказа.
         */
        String transportationOrderNumber;

        /**
         * Номер последнего изменения заказа.
         */
        Integer transportationOrderChangeNumber;

        @SuppressWarnings("unused")
        public String getFormattedShippingPeriod() {
            return StringUtils.capitalize(convertToNominativeCase(shippingPeriod));
        }

        /**
         * Метод используется для выведения данных в печатной форме, в колонке "Покупатель".
         */
        @SuppressWarnings("unused")
        public String getBuyerName() {
            return PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION.equals(planBatchType)
                    ? customerName
                    : producerName;
        }
    }
}
