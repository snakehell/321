package com.icicall.lukoil.superproject.common.web.downloadreports.portshipmentsinformation;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel отчет из РМ "Оперативная информация об отгрузках в портах".
 */
@Value
@Builder
public class PortShipmentsInformationPrintedForm {
    /**
     * Порт.
     */
    String port;
    /**
     * Строки отчета.
     * Одна строка выгрузки содержит информацию об одной танкерной номинации.
     */
    @Builder.Default
    List<PortInformationPrintedFormPosition> positions = new ArrayList<>();
}
