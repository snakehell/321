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

    static UploadActGroupKey buildDrainKey(TransshipmentActData transshipmentActData) {
        return new UploadActGroupKey(RECEIPT,
                transshipmentActData.getActNumber(RECEIPT).getValue(),
                transshipmentActData.getActDate(RECEIPT).getValue(),
                null,
                transshipmentActData.isEnabledFifo());
    }

    static UploadActGroupKey buildLoadKey(TransshipmentActData transshipmentActData) {
        return new UploadActGroupKey(DISPATCH,
                transshipmentActData.getActNumber(DISPATCH).getValue(),
                transshipmentActData.getActDate(DISPATCH).getValue(),
                transshipmentActData.getLoadingVehicleNumber(),
                transshipmentActData.isEnabledFifo());
    }
}
