package com.icicall.lukoil.superproject.common.web.cargomovement.printedform;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel отчет из РМ "Движение грузов".
 */
@Value
@Builder
public class CargoMovementPrintedForm {

    /**
     * Дата С (из фильтра в РМ).
     */
    LocalDate sinceDate;

    /**
     * Дата По (из фильтра в РМ).
     */
    LocalDate tillDate;

    /**
     * Тип отчета.
     */
    ReportDataType reportDataType;

    /**
     * Тип груза.
     */
    CargoType cargoType;

    /**
     * Строки отчета.
     * Одна строка выгрузки содержит информацию об одной позиции акта.
     */
    @Builder.Default
    List<CargoMovementPrintedFormPosition> positions = new ArrayList<>();

    /**
     * Признак необходимости формирования полного отчета.
     * @return {@code true}, если выгружаем акты приема/отгрузки, иначе {@code false}.
     */
    public boolean isFullVersion() {
        return reportDataType != ReportDataType.SHIPMENT;
    }

    @SuppressWarnings("unused")
    public boolean isReceiptTransshipment() {
        return reportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT;
    }

    public boolean isOilProduct() {
        return cargoType == CargoType.OIL_PRODUCT;
    }

    /**
     * Получение количества колонок в выгружаемом отчете для формирования области печати. <br/>
     * В случае выгрузки полного отчета (на основании актов приема/отгрузки) указываем все колонки в шаблоне,
     * иначе указываем частичную область (на основании отгрузок с НПЗ)
     * @return количество колонок.
     */
    public int getColumnsCount() {
        if (isFullVersion()) {
            return isOilProduct()
                    ? 41
                    : 43;
        }

        return 15;
    }

    /**
     * Получение количества строк в выгружаемом отчете для формирования области печати.
     * @return количество строк.
     */
    public int getRowsCount() {
        return getPositions().size();
    }
}
