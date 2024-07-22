package com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata;

import lombok.Value;

import java.util.List;

/**
 * Excel отчет из РМ "Краткий реестр данных по отгрузкам".
 */
@Value
public class BriefRegisterShipmentDataPrintedForm {

    /**
     * Условие отгрузки: морской транспорт и водный транспорт.
     */
    List<BriefRegisterWaterShipmentDataPrintedForm> briefRegisterWaterShipmentDataPrintedForms;

    /**
     * Условие отгрузки: трубопровод.
     */
    List<BriefRegisterPipeShipmentDataPrintedForm> briefRegisterPipeShipmentDataPrintedForms;
}
