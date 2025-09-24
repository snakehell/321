package com.icicall.lukoil.superproject.common.web.cargomovement;

import lombok.Value;

import java.io.Serializable;
import java.time.LocalDate;

@Value
public class PlanBatchInfoDto implements Serializable {
    Integer id;
    LocalDate date;
}
