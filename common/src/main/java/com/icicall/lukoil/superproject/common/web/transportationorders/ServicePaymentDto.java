package com.icicall.lukoil.superproject.common.web.transportationorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.enums.Unit;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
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
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ServicePaymentDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    MaterialTechnicalResourceNodeDto service;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    CurrencyDto currency;
    BigDecimal paymentSum;
    BigDecimal taxSum;
    BigDecimal taxRate;
    BigDecimal totalSum;
    BigDecimal tariffRate;
    Unit unit;
    LocalDate startDate;
    BigDecimal serviceLength;
    boolean headLossCalculated;
    Integer documentTypeId;
    Integer paymentAssignmentOrderNumber;
    boolean deleted;
    UUID relatedServicePaymentId;
}
