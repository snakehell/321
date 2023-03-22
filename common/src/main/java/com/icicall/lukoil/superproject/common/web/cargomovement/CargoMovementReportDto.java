package com.icicall.lukoil.superproject.common.web.cargomovement;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoMovementReportDto implements Serializable, Identifiable {
    @EqualsAndHashCode.Include
    UUID id;
    TransferStatus transferStatus;
    String shipmentConditionName;
    String number;
    LocalDate date;
    String mtrName;
    DocumentType documentType;
    BigDecimal volume;
    String vehicleNumber;
    String operationPointName;
    String shipmentPointName;
    String destinationPointName;
    String manufacturerName;

    boolean selected;
}
