package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.DISPATCH;
import static com.icicall.lukoil.superproject.common.web.cargomovement.Operation.RECEIPT;

@Value
class UploadActGroupKey {
    Operation operation;
    String number;
    LocalDate date;
    String vehicleNumber;
    boolean enabledFifo;

    boolean isValid() {
        return StringUtils.hasText(number) && date != null;
    }

    static UploadActGroupKey buildDrainKey(ConvertedData convertedData) {
        return new UploadActGroupKey(RECEIPT,
                convertedData.getActNumber(RECEIPT).getValue(),
                convertedData.getActDate(RECEIPT).getValue(),
                null,
                convertedData.isEnabledFifo());
    }

    static UploadActGroupKey buildLoadKey(ConvertedData convertedData) {
        return new UploadActGroupKey(DISPATCH,
                convertedData.getActNumber(DISPATCH).getValue(),
                convertedData.getActDate(DISPATCH).getValue(),
                convertedData.getLoadingVehicleNumber(),
                convertedData.isEnabledFifo());
    }
}
