package com.icicall.lukoil.superproject.common.web.downloadreports.fullregistershipmentsdata;

import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Excel отчет из РМ "Полный реестр отгрузок".
 */
@Value
@Builder
public class FullRegisterShipmentsPrintedForm {

    /**
     * "Дата с" в заголовке.
     */
    YearMonth sinceDate;

    /**
     * "Дата по" в заголовке.
     */
    YearMonth tillDate;

    /**
     * Данные для заполнения таблицы.
     */
    @Builder.Default
    List<FullRegisterShipmentsDataPrintedForm> data = new ArrayList<>();

    @Value
    @Builder
    public static class FullRegisterShipmentsDataPrintedForm {
        /**
         * Дата документа.
         */
        Date date;

        /**
         * Производитель.
         * (Используется в получении покупателя)
         * @see #getCustomer()
         */
        String producer;

        /**
         * Район сбыта.
         */
        String salesPlace;

        /**
         * Английское наименование танкера.
         */
        String tankerName;

        /**
         * Масса брутто, т.
         */
        BigDecimal amountGross;

        /**
         * Масса нетто, т.
         */
        BigDecimal amount;

        /**
         * Масса нетто ГОСТ, т.
         */
        BigDecimal amountGost;

        /**
         * Номер МП.
         */
        String fullTelegramNumber;

        /**
         * Номер ЗП.
         */
        String paymentAssigmentNumber;

        /**
         * Контракт сбытовой/агентский.
         */
        String salesContract;

        /**
         * Договор комиссии/закупки (используется в getPurchaseContract).
         */
        String purchaseContract;

        /**
         * Временная ГТД.
         */
        String temporaryDeclaration;

        /**
         * Полная ГТД.
         */
        String fullDeclaration;

        /**
         * Используется для получения страны.
         * @see #getCountry()
         */
        @Getter(AccessLevel.NONE)
        String countryForAgentOil;

        /**
         * Используется для получения страны.
         * @see #getCountry()
         */
        String customerCountry;

        /**
         * Рынок.
         */
        Market market;

        /**
         * Продукт.
         */
        String mtr;

        /**
         * Пункт отправления.
         */
        String departurePoint;

        /**
         * Маршрут.
         */
        String route;

        /**
         * Тип партии.
         */
        PlanBatchType planBatchType;

        /**
         * Используется для инкотермс 2.
         * @see #getIncoterms()
         */
        String incoterms;

        /**
         * Используется для инкотермс 2 (стандартное значение).
         * @see #getIncoterms()
         */
        @Getter(AccessLevel.NONE)
        String defaultIncoterms;

        /**
         * Пункт разгрузки.
         * Помимо этого используется для получения страны
         * @see #getCountry()
         */
        String unloadPoint;

        /**
         * Покупатель.
         * @see #getCustomer()
         */
        String customer;

        /**
         * Примечание.
         */
        String note;

        /**
         * Сорт нефти.
         */
        String oilType;

        /**
         * Лицензионные участки.
         */
        String licenseAreas;

        /**
         * Договор комиссии/закупки.
         */
        public String getPurchaseContract() {
            return planBatchType == PlanBatchType.AGENT_OIL
                    ? salesContract
                    : purchaseContract;
        }

        /**
         * Инкотермс 2.
         */
        public String getIncoterms() {
            return incoterms == null
                    ? defaultIncoterms
                    : incoterms;
        }

        /**
         * Страна.
         */
        public String getCountry() {
            if (planBatchType == PlanBatchType.AGENT_OIL) {
                return countryForAgentOil;
            }

            return unloadPoint == null
                    ? customerCountry
                    : unloadPoint;
        }

        /**
         * Покупатель.
         */
        public String getCustomer() {
            return planBatchType == PlanBatchType.AGENT_OIL
                    ? producer
                    : customer;
        }

        /**
         * Полная (временная) ГТД.
         */
        @SuppressWarnings("unused")
        public String getTemporaryOrFullDeclaration() {
            return fullDeclaration == null
                    ? temporaryDeclaration
                    : fullDeclaration;
        }

        /**
         * Назначение.
         */
        @SuppressWarnings("unused")
        public String getDesignation() {
            return Optional.ofNullable(tankerName)
                    .orElse(salesPlace);
        }
    }
}
