package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActPositionDto {
    @EqualsAndHashCode.Include
    UUID id;
    TransshipmentActDto act;
    String externalCode;
    String order;
    String materialName;
    boolean deleted;
    String vehicleNumber;
    BigDecimal quantityNet;
    String uomCode;
    String routeTelegramNumber;
    LocalDate routeTelegramDate;
    String actNumberPrevious;
    LocalDate actDatePrevious;
    String vehicleNumberPrevious;

    UUID messageId;

    boolean chosen = false;
}
