package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPlacementExcelExporter.MULTIPLE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPlacementExcelExporter.SINGLE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ATTORNEY;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ATTORNEY_DATE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_BIG_DECIMAL_VALUE;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_BOOLEAN;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_EMPOWERMENT_NUMBER;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_HEADER_INFO;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_INTEGER;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ITEM;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_ITEMS;
import static com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.DefaultValues.DEFAULT_VALUE;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPrintedForm {
    public static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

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
    @Builder.Default
    Boolean isCreation = DEFAULT_BOOLEAN;

    /**
     * Булево поле, определяющее тип отчета (одиночный или множественный).
     */
    @Builder.Default
    Boolean isSingle = DEFAULT_BOOLEAN;

    /**
     * Данные доверенности.
     */
    @Builder.Default
    AttorneyPrintedForm attorney = DEFAULT_ATTORNEY;

    @Data
    @Builder
    public static class TransportationOrderPrintedFormItem {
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
        @Builder.Default
        Boolean headLossCalculated = DEFAULT_BOOLEAN;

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
        @Builder.Default
        Boolean isExport = DEFAULT_BOOLEAN;
    }

    @Data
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

    @Data
    @Builder
    public static class TransportationOrderPrintedFormHeaderInfo {
        /**
         * Текущий месяц прописью и год (Пример - Июль 2023).
         */
        @Builder.Default
        String currentYearMonth = DEFAULT_VALUE;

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
        @Builder.Default
        Boolean headLossCalculated = DEFAULT_BOOLEAN;

    }

    public String getTemplatePath() {
        return isSingle
                ? SINGLE
                : MULTIPLE;
    }

    public String getFilename() {
        String fileName;

        if (isCreation) {
            fileName = isSingle
                    ? "transportationOrder"
                    : "transportationOrderMultiple";
        } else {
            fileName = isSingle
                    ? "transportationOrderCorrection"
                    : "transportationOrderCorrectionMultiple";
        }

        return fileName;
    }

    public List<String> getParametersForFilename() {
        var formattedDate = PrintedFormHelper.DATE_TIME_FORMATTER.format(LocalDateTime.now());

        return isSingle
                ? List.of(getItem().getSalesOrder(), formattedDate)
                : List.of(formattedDate);
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class DefaultValues {
        static final String DEFAULT_VALUE = "";
        static final Integer DEFAULT_INTEGER = 0;
        static final BigDecimal DEFAULT_BIG_DECIMAL_VALUE = BigDecimal.ZERO;
        static final String DEFAULT_EMPOWERMENT_NUMBER = "Д - 4891";
        static final LocalDate DEFAULT_ATTORNEY_DATE = LocalDate.of(2022, 12, 15);
        static final Boolean DEFAULT_BOOLEAN = null;
        static final TransportationOrderPrintedFormHeaderInfo DEFAULT_HEADER_INFO =
                TransportationOrderPrintedFormHeaderInfo.builder().build();
        static final TransportationOrderPrintedFormItem DEFAULT_ITEM =
                TransportationOrderPrintedFormItem.builder().build();
        static final List<TransportationOrderPrintedFormItem> DEFAULT_ITEMS = new ArrayList<>();
        static final AttorneyPrintedForm DEFAULT_ATTORNEY = AttorneyPrintedForm.builder().build();
    }
}
