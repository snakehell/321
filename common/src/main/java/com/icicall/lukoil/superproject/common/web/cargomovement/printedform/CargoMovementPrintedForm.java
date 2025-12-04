package com.icicall.lukoil.superproject.common.web.cargomovement.printedform;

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
     * Строки отчета.
     * Одна строка выгрузки содержит информацию об одной позиции акта.
     */
    @Builder.Default
    List<CargoMovementPrintedFormPosition> positions = new ArrayList<>();

    @SuppressWarnings("unused")
    public boolean isShipment() {
        return reportDataType == ReportDataType.SHIPMENT;
    }

    @SuppressWarnings("unused")
    public boolean isReceiptTransshipment() {
        return reportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT;
    }

    /**
     * Получение количества строк в выгружаемом отчете для формирования области печати.
     * @return количество строк.
     */
    public int getRowsCount() {
        return getPositions().size();
    }
}
