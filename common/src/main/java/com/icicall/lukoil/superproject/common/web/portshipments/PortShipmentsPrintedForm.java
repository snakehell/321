package com.icicall.lukoil.superproject.common.web.portshipments;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel отчет из РМ "Отгрузки в портах".
 */
@Value
@Builder
public class PortShipmentsPrintedForm {
    /**
     * Порт.
     */
    String port;
    /**
     * Строки отчета.
     * Одна строка выгрузки содержит информацию об одной танкерной номинации.
     */
    @Builder.Default
    List<PortShipmentsPrintedFormPosition> positions = new ArrayList<>();
}
