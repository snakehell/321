package com.icicall.lukoil.superproject.application.arrivalinfo;

import com.icicall.lukoil.superproject.domain.main.utils.ArrivalInfoContent;
import lombok.NonNull;

import java.time.LocalDate;
import java.util.List;

public interface ArrivaInfoForUpdateQuery {
    List<ArrivalInfoContent> perform(@NonNull LocalDate waybillDate,
                                     @NonNull String waybillNumber,
                                     @NonNull String vehicleNumber);
}
