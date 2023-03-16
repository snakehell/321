package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractDto {
    @EqualsAndHashCode.Include
    UUID id;
    String code;
    ContractType contractType;
    LocalDate creationDate;
    String userName;
    TradeDocumentType tradeDocumentType;
    LocalDate startDate;
    LocalDate endDate;
    String salesOrganization;
    DistributionChannel distributionChannel;
    Division division;
    String customer;
    String registryNumber;
    String fullNumber;
    String additionalAgreementNumber;
    String quantityConversionTable;
    boolean active;
    List<OilTypeDto> oilTypes;
    List<ContractPositionDto> positions;
}
