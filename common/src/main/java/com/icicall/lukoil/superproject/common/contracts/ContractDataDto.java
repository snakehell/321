package com.icicall.lukoil.superproject.common.contracts;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder
public class ContractDataDto implements Serializable, ContractContentDto {
    UUID contractId;
    String registryNumber;
    String fullNumber;
    String additionalAgreementNumber;
    UUID contractPositionId;
    UUID customerId;
    String customerName;
    UUID mtrNodeId;
    String materialName;
    UUID supplyConditionId;
    String supplyConditionName;
    UUID supplyDirectionId;
    String supplyDirectionName;
    LocalDate startDate;
    LocalDate endDate;
}
