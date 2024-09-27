package com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;

/**
 * Excel отчет из РМ "Параметры баррелизации".
 */
@Value
public class BarrelParametersPrintedForm {
    YearMonth sincePeriod;
    YearMonth tillPeriod;

    @Getter(AccessLevel.NONE)
    EnumMap<BarrelParametersPrintedFormType, List<BarrelParametersDetailPrintedForm>> barrelParameters
            = new EnumMap<>(BarrelParametersPrintedFormType.class);

    public List<BarrelParametersDetailPrintedForm> get(BarrelParametersPrintedFormType oilQualityType) {
        return barrelParameters.get(oilQualityType);
    }

    public void put(BarrelParametersPrintedFormType oilQualityType,
                    List<BarrelParametersDetailPrintedForm> barrelParameters) {
        this.barrelParameters.put(oilQualityType, barrelParameters);
    }

    public boolean isEmpty() {
        return barrelParameters.isEmpty();
    }

    public int getPrintAreaRowsCount(BarrelParametersPrintedFormType barrelParametersType) {
        // Дефолтное количество строк вне таблицы.
        int commonRowsCount = 5;

        return barrelParameters.getOrDefault(barrelParametersType, List.of()).size() + commonRowsCount;
    }

    @Value
    @Builder
    public static class BarrelParametersDetailPrintedForm {
        /**
         * Район сбыта.
         */
        String salesPlace;

        /**
         * Сорт нефти.
         */
        String oilType;

        /**
         * Масса нетто, т.
         */
        BigDecimal netMass;

        /**
         * Объем, баррели.
         */
        BigDecimal volumeBarrels;
    }
}
