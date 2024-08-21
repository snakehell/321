package com.icicall.lukoil.superproject.common.web.downloadreports.oilquality;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;

/**
 * Excel отчет из РМ "Качество нефти".
 */
@Value
public class OilQualityPrintedForm {
    YearMonth sincePeriod;
    YearMonth tillPeriod;
    EnumMap<OilQualityType, List<OilQualityDetailPrintedForm>> actsMap = new EnumMap<>(OilQualityType.class);

    public int getPrintAreaRowsCount(OilQualityType oilQualityType) {
        // Дефолтное количество строк вне таблицы.
        int commonRowsCount = 6;

        return Optional.ofNullable(actsMap.get(oilQualityType))
                .map(printedFormList -> printedFormList.size() + commonRowsCount)
                .orElse(0);
    }

    @Value
    @Builder
    public static class OilQualityDetailPrintedForm {
        /**
         * Номер документа.
         *
         * <p>Листы отчета: Коносаменты, Акты
         */
        String documentNumber;

        /**
         * Дата документа.
         */
        Date documentDate;

        /**
         * Район сбыта.
         */
        String salesPlace;

        /**
         * Сорт нефти.
         */
        String oilType;

        /**
         * Если поле танкера заполнено, название танкера, актуальное на дату документа.
         * <br>
         * Иначе значение из поля {@code salesPlace}
         *
         * <p>Листы отчета: Акты, Агентские
         */
        String designation;

        /**
         * Английское наименование танкера.
         *
         * <p>Листы отчета: Коносаменты
         */
        String tankerName;

        /**
         * Номер МП.
         *
         * <p>Листы отчета: Акты, Агентские
         */
        String routeTelegramNumber;

        /**
         * Производитель.
         *
         * <p>Листы отчета: Акты, Агентские
         */
        String producer;

        /**
         * Масса брутто, т.
         */
        BigDecimal grossMass;

        /**
         * Масса нетто, т.
         */
        BigDecimal netMass;

        /**
         * Объем, баррели.
         */
        BigDecimal volumeBarrels;

        /**
         * Содержание воды (массовая доля), %.
         */
        BigDecimal waterMassPercentage;

        /**
         * Содержание хлорсод. солей (массовая доля), %.
         */
        BigDecimal chlorineSaltsMassPercentage;

        /**
         * Содержание механических примесей (массовая доля), %.
         */
        BigDecimal sedimentsMassPercentage;

        /**
         * Содержание серы (массовая доля), %.
         */
        BigDecimal sulfurMassPercentage;

        /**
         * Содержание хлорсод. солей (массовая концентрация), мг/дм³.
         */
        BigDecimal chlorineSaltsMassConcentration;

        /**
         * Плотность нефти при 20 °C, г/куб. см.
         */
        BigDecimal oilDensityAt20Degrees;

        /**
         * Плотность нефти при 15 °C, г/куб. см.
         */
        BigDecimal oilDensityAt15Degrees;

        public String getDesignation() {
            return Optional.ofNullable(tankerName)
                    .orElse(salesPlace);
        }
    }
}
