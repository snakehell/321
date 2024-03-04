package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class RouteTelegramNumberReportDto implements Serializable {
    String fullNumber;
    String minNumber;
    String maxNumber;
}
