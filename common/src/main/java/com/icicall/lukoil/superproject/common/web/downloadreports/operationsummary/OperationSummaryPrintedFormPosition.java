package com.icicall.lukoil.superproject.common.web.downloadreports.operationsummary;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Date;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.utils.Constants.UNKNOWN_TANKER;

@Value
@Builder
public class OperationSummaryPrintedFormPosition {

    /**
     * Английское название танкера.
     */
    String tankerName;

    /**
     * КССС код условия отгрузки.
     */
    String shipmentConditionCode;

    /**
     * Наименование района сбыта.
     */
    String salesPlaceName;

    /**
     * Дата документа.
     */
    Date documentDate;

    /**
     * Контракт сбытовой/агентский.
     */
    String contractNumber;

    /**
     * Последнее число из ГТД.
     */
    String ccdLastNumber;

    /**
     * Номер МП.
     */
    String routeTelegramNumber;

    /**
     * Масса брутто, т.
     */
    BigDecimal volumeTonGross;

    /**
     * Масса нетто, т.
     */
    BigDecimal volumeTon;

    /**
     * Объем баррелей, т.
     */
    BigDecimal volumeBarrel;

    /**
     *  Масса нетто ГОСТ, т.
     */
    BigDecimal volumeTonGost;

    /**
     * Статус.
     */
    LoadingStatus loadingStatus;

    public String getDestination() {
        if (documentDate != null) {
            return tankerName == null
                    ? salesPlaceName
                    : tankerName;
        } else {
            if (shipmentConditionCode.equals(PIPE)) {
                return salesPlaceName;
            }

            if (shipmentConditionCode.equals(SEA)) {
                return UNKNOWN_TANKER;
            }
        }
        return null;
    }
}
