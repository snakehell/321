package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.EqualsAndHashCode;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;

@Value
class UploadActGroupKey {
    Operation operation;
    String number;
    LocalDate date;
    ShipmentConditionDto shipmentCondition;
    @EqualsAndHashCode.Exclude
    String destinationPointCode;
    RouteNodeDto destinationPoint;
    String vehicleNumber;
    boolean enabledActUpdates;
    boolean dynamicNumber;
    BigDecimal actAmountTotal;
    UomDto tonUom;
    boolean enabledDestinationPointCheck;

    boolean isValid() {
        return (StringUtils.hasText(number) || dynamicNumber)
                && date != null;
    }

    static UploadActGroupKey buildDrainKey(ConvertedData convertedData) {
        return new UploadActGroupKey(RECEIPT,
                convertedData.getDrainActNumber(),
                convertedData.getDrainActDate(),
                convertedData.getDrainShipmentCondition(),
                null,
                null,
                null,
                convertedData.isEnabledDrainActUpdates(),
                convertedData.isEnabledFullDrain(),
                null,
                convertedData.getTonUom(),
                false);
    }

    static UploadActGroupKey buildLoadKey(ConvertedData convertedData) {
        BigDecimal actAmountTotal = convertedData.getLoadingAmountTotal() != null
                ? convertedData.getLoadingAmountTotal().multiply(convertedData.getConversionRate())
                : null;
        String loadingDestinationPointCode = convertedData.isEnabledDestinationPointCheck()
                ? null
                : convertedData.getLoadingDestinationPointCode();
        RouteNodeDto loadingDestinationPoint = convertedData.isEnabledDestinationPointCheck()
                ? null
                : convertedData.getLoadingDestinationPoint();

        return new UploadActGroupKey(DISPATCH,
                convertedData.getLoadingActNumber(),
                convertedData.getLoadingActDate(),
                convertedData.getLoadingShipmentCondition(),
                loadingDestinationPointCode,
                loadingDestinationPoint,
                convertedData.getLoadingVehicleNumber(),
                convertedData.isEnabledLoadingActUpdates(),
                false,
                actAmountTotal,
                convertedData.getTonUom(),
                convertedData.isEnabledDestinationPointCheck());
    }

    @EqualsAndHashCode.Include
    String getDestinationPointCodeForEquals() {
        return destinationPointCode == null
                ? null
                : destinationPointCode.toLowerCase();
    }
}
