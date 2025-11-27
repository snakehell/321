package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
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
    String parentContractNumber;
    UUID contractPositionId;
    CounterpartyDto customer;
    MaterialTechnicalResourceDto material;
    UUID supplyConditionId;
    String supplyConditionName;
    SupplyDirectionDto supplyDirection;
    LocalDate startDate;
    LocalDate endDate;

    public String getMasterContractNumber() {
        return parentContractNumber != null ? parentContractNumber : fullNumber;
    }
}
