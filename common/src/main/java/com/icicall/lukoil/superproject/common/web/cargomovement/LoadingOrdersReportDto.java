package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
public class LoadingOrdersReportDto implements Serializable {
    String loadingOrdersInfo;
    LocalDate minOrderDate;
    LocalDate maxOrderDate;
}
