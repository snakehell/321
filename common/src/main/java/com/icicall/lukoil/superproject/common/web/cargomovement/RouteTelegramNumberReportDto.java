package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteTelegramNumberReportDto {
    String fullNumber;
    String minNumber;
    String maxNumber;
}
