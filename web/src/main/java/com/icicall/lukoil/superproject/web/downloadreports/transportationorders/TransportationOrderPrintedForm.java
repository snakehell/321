package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ATTORNEY;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ATTORNEY_DATE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_BIG_DECIMAL_VALUE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_EMPOWERMENT_NUMBER;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_HEADER_INFO;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_INTEGER;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ITEM;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ITEMS;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_VALUE;

@Value
@Builder
public class TransportationOrderPrintedForm {
    /**
     * Верхняя информация.
     */
    @Builder.Default
    TransportationOrderPrintedFormHeaderInfo headerInfo = DEFAULT_HEADER_INFO;

    /**
     * Данные заказа ТН (применимо для одиночного отчета).
     */
    @Builder.Default
    TransportationOrderPrintedFormItem item = DEFAULT_ITEM;

    /**
     * Данные заказов ТН (применимо для множественного отчета).
     */
    @Builder.Default
    List<TransportationOrderPrintedFormItem> items = DEFAULT_ITEMS;

    /**
     * Булево поле, определяющее тип отчета (создание или корректировка).
     */
    boolean creation;

    /**
     * Булево поле, определяющее тип отчета (одиночный или множественный).
     */
    boolean single;

    /**
     * Тип груза (не используется в печатной форме, нужно для определения типа шаблона).
     */
    CargoType cargoType;

    /**
     * Данные доверенности.
     */
    @Builder.Default
    AttorneyPrintedForm attorney = DEFAULT_ATTORNEY;

    /**
     * ФИО ответственного исполнителя: Иванов Иван Иванович.
     */
    @Builder.Default
    String executive = DEFAULT_VALUE;

    /**
     * Номер телефона ответственного исполнителя.
     */
    @Builder.Default
    String executivePhoneNumber = DEFAULT_VALUE;

    /**
     * Минимальное количество строк для корректной работы области печати.
     */
    @Builder.Default
    int singleTemplateDefaultRows = 40;

    /**
     * Минимальное количество колонок для корректной работы области печати.
     */
    @Builder.Default
    int singleTemplateDefaultCols = 3;

    /**
     * Минимальное количество строк для корректной работы области печати.
     */
    @Builder.Default
    int multipleTemplateDefaultRows = 34;

    /**
     * Минимальное количество колонок для корректной работы области печати.
     */
    @Builder.Default
    int multipleTemplateCreationDefaultCols = 5;

    /**
     * Минимальное количество колонок для корректной работы области печати.
     * Во множественном заказе при корректировке добавляются еще 2 колонки, поэтому учитываются 7 колонок.
     */
    @Builder.Default
    int multipleTemplateCorrectionDefaultCols = 7;

    @Value
    @Builder
    public static class TransportationOrderPrintedFormItem {
        /**
         * Грузоотправитель.
         */
        @Builder.Default
        String consignor = DEFAULT_VALUE;

        /**
         * Плательщик тарифа.
         */
        @Builder.Default
        String tariffPayer = DEFAULT_VALUE;

        /**
         * Расчет потерь.
         * true - расчет с начала маршрута, false - расчет с конца маршрута.
         */
        boolean headLossCalculated;

        /**
         * Номер Заказа.
         */
        @Builder.Default
        String salesOrder = DEFAULT_VALUE;

        /**
         * Номер версии.
         */
        @Builder.Default
        Integer changeNumber = DEFAULT_INTEGER;

        /**
         * Номер договора.
         */
        @Builder.Default
        String contractNumber = DEFAULT_VALUE;

        /**
         * Марка нефтепродукта.
         */
        @Builder.Default
        String material = DEFAULT_VALUE;

        /**
         * Количество нефтепродукта, т (текущее / измененное).
         */
        @Builder.Default
        BigDecimal materialQuantity = DEFAULT_BIG_DECIMAL_VALUE;

        /**
         * Количество нефтепродукта, т (форматированное).
         */
        @Builder.Default
        String materialQuantityFormatted = DEFAULT_VALUE;

        /**
         * Количество нефтепродукта, т (до изменения).
         */
        @Builder.Default
        BigDecimal materialQuantityBefore = DEFAULT_BIG_DECIMAL_VALUE;

        /**
         * НПЗ - производитель.
         */
        @Builder.Default
        String producer = DEFAULT_VALUE;

        /**
         * Пункт отправления.
         */
        @Builder.Default
        String departurePoint = DEFAULT_VALUE;

        /**
         * Пункт назначения.
         */
        @Builder.Default
        String destinationPoint = DEFAULT_VALUE;

        /**
         * Страна назначения.
         */
        @Builder.Default
        String destinationCountry = DEFAULT_VALUE;

        /**
         * Грузополучатель.
         */
        @Builder.Default
        String consignee = DEFAULT_VALUE;

        /**
         * Категория поставки/Рынок.
         * Внутренний или Экспорт.
         */
        @Builder.Default
        String market = DEFAULT_VALUE;

        /**
         * Экспортер.
         */
        @Builder.Default
        String exporter = DEFAULT_VALUE;

        /**
         * № Позиции в порту.
         */
        @Builder.Default
        String portPositionNumber = DEFAULT_VALUE;

        /**
         * Дата начала отгрузки.
         */
        @Builder.Default
        String shippingDateSince = DEFAULT_VALUE;

        /**
         * Дата окончания отгрузки.
         */
        @Builder.Default
        String shippingDateTill = DEFAULT_VALUE;

        /**
         * Декларация на товары.
         */
        @Builder.Default
        String ccd = DEFAULT_VALUE;

        /**
         * Получатель по декларации на товары.
         */
        @Builder.Default
        String ccdRecipient = DEFAULT_VALUE;

        /**
         * Прочие условия (пока остаются пустыми).
         */
        @Builder.Default
        String conditions = DEFAULT_VALUE;

        /**
         * Примечания (пока остаются пустыми).
         */
        @Builder.Default
        String notes = DEFAULT_VALUE;

        /**
         * Булево поле, определяющее тип рынка.
         */
        boolean export;

        /**
         * Булево поле, определяющее условие отгрузки (Морской транспорт).
         */
        boolean sea;

        /**
         * Владелец графика.
         */
        String scheduleOwnerName;

        /**
         * Имя подписанта.
         */
        @Builder.Default
        String signatoryName = DEFAULT_VALUE;

        /**
         * Отчество подписанта.
         */
        @Builder.Default
        String signatoryMiddleName = DEFAULT_VALUE;

        /**
         * Фамилия подписанта.
         */
        @Builder.Default
        String signatoryLastName = DEFAULT_VALUE;

        /**
         * Номер доверенности подписанта.
         */
        @Builder.Default
        String authorityDocumentNumber = DEFAULT_VALUE;

        /**
         * Дата доверенности подписанта.
         */
        String authorityDocumentDate;

        @SuppressWarnings("unused")
        public String getTransportationOrderSignatoryFormattedName() {
            return FullNameFormatUtils.formatStartingWithInitials(
                    signatoryName, signatoryMiddleName, signatoryLastName);
        }
    }

    @Value
    @Builder
    public static class AttorneyPrintedForm {
        /**
         * Номер доверенности.
         */
        @Builder.Default
        String attorneyNumber = DEFAULT_EMPOWERMENT_NUMBER;

        /**
         * Дата доверенности.
         */
        @Builder.Default
        LocalDate attorneyDate = DEFAULT_ATTORNEY_DATE;
    }

    @Value
    @Builder
    public static class TransportationOrderPrintedFormHeaderInfo {
        /**
         * Номер плановой партии.
         */
        @Builder.Default
        String planBatchNumber = DEFAULT_VALUE;

        /**
         * Период отгрузки прописью и год (Пример - Июль 2023).
         */
        @Builder.Default
        String shippingPeriod = DEFAULT_VALUE;

        /**
         * Грузоотправитель.
         */
        @Builder.Default
        String consignor = DEFAULT_VALUE;

        /**
         * Тип груза.
         */
        @Builder.Default
        String cargoType = DEFAULT_VALUE;

        /**
         * Плательщик тарифа.
         */
        @Builder.Default
        String tariffPayer = DEFAULT_VALUE;

        /**
         * Расчет потерь.
         * true - расчет с начала маршрута, false - расчет с конца маршрута.
         */
        boolean headLossCalculated;

        /**
         * Текущая дата формирования (или корректировки) заказа.
         */
        @Builder.Default
        String currentDate = DEFAULT_VALUE;

        /**
         * Исходящий номер письма.<br>
         * <br>
         * Для одиночных заказов:<br>
         * Формат: Н-07-12 (Н-07-12/1 при корректировке),<br>
         * Н или Н/ПР - тип груза,<br>
         * 07 - месяц формирования заказа,<br>
         * 12 - исходящий номер письма,<br>
         * /1 - версия корректировки заказа.<br>
         *<br>
         * Для множественных заказов:<br>
         * Формат: н/пр - 07 - 12 (н/пр - 07 - 12/1 при корректировке),<br>
         * н/пр - тип груза,<br>
         * 07 - месяц формирования заказа,<br>
         * 12 - исходящий номер письма,<br>
         * /1 - версия корректировки заказа.
         */
        @Builder.Default
        String outgoingNumberFull = DEFAULT_VALUE;

        /**
         * Исходящий номер письма предыдущего заказа такого же формата, как в поле {@code outgoingNumberFull}.
         * Применимо к множественным заказам, где необходимо указать предыдущий номер и дату исходящего номера.
         */
        @Builder.Default
        String previousOrderOutgoingNumberFull = DEFAULT_VALUE;

        /**
         * Дата исходящего номера письма предыдущего заказа.
         * Применимо к множественным заказам, где необходимо указать предыдущий номер и дату исходящего номера.
         */
        @Builder.Default
        String previousOrderOutgoingDate = DEFAULT_VALUE;

        /**
         * Номер месячной заявки.
         */
        @Builder.Default
        String monthlyRequestNumber = DEFAULT_VALUE;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class DefaultValues {
        static final String DEFAULT_VALUE = "";
        static final Integer DEFAULT_INTEGER = 0;
        static final BigDecimal DEFAULT_BIG_DECIMAL_VALUE = BigDecimal.ZERO;
        static final String DEFAULT_EMPOWERMENT_NUMBER = "";
        static final LocalDate DEFAULT_ATTORNEY_DATE = null;
        static final TransportationOrderPrintedFormHeaderInfo DEFAULT_HEADER_INFO =
                TransportationOrderPrintedFormHeaderInfo.builder().build();
        static final TransportationOrderPrintedFormItem DEFAULT_ITEM =
                TransportationOrderPrintedFormItem.builder().build();
        static final List<TransportationOrderPrintedFormItem> DEFAULT_ITEMS = new ArrayList<>();
        static final AttorneyPrintedForm DEFAULT_ATTORNEY = AttorneyPrintedForm.builder().build();
    }
}
