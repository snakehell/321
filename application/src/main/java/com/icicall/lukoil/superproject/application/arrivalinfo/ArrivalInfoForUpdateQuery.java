package com.icicall.lukoil.superproject.application.arrivalinfo;

import lombok.NonNull;

import java.time.LocalDate;
import java.util.List;

public interface ArrivalInfoForUpdateQuery {
    List<ArrivalInfoContent> perform(@NonNull LocalDate waybillDate,
                                     @NonNull String waybillNumber,
                                     @NonNull String vehicleNumber);
}
