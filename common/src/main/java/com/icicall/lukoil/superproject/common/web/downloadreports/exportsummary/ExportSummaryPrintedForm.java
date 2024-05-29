package com.icicall.lukoil.superproject.common.web.downloadreports.exportsummary;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToNominativeCase;


/**
 * Excel отчет из РМ "Сводка по экспорту".
 */
@Value
@Builder
public class ExportSummaryPrintedForm {
    /**
     * Период, на который формируется отчет.
     */
    YearMonth dataPeriod;

    /**
     * Ответсвенное лицо в отчете.
     */
    ResponsiblePersonDto responsible;

    /**
     * Исполнительное лицо в отчете.
     */
    ResponsiblePersonDto executive;

    /**
     * Позиции отчета. Одна позиция равна сумме фактических объемов, связанных с позициями
     * одной танкерной номинации, принадлежащих месяцу фильтра отчета и одному танкеру.
     */
    @Builder.Default
    List<ExportDeal> deals = new ArrayList<>();

    @SuppressWarnings("unused")
    public String getFormattedDataPeriod() {
        String formattedDataPeriod = convertToNominativeCase(dataPeriod);

        return formattedDataPeriod != null
                ? StringUtils.capitalize(formattedDataPeriod)
                : null;
    }

    @Value
    @Builder
    public static class ExportDeal {
        /**
         * Тип груза.
         */
        CargoType cargoType;

        /**
         * Количество, тыс. т.
         */
        BigDecimal amount;

        /**
         * Наименование судна.
         */
        String vesselName;

        /**
         * Номер IMO судна.
         */
        Integer vesselImo;

        /**
         * Государство администрации флага судна.
         */
        String flagResidencyName;

        /**
         * Порт отправления.
         */
        String departurePort;

        /**
         * Дата отправления.
         */
        Date departureDate;

        /**
         * Порт прибытия.
         */
        String arrivalPort;
    }
}
