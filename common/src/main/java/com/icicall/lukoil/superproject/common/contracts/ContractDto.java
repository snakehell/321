package com.icicall.lukoil.superproject.common.contracts;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ContractDto implements Serializable {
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
    CounterpartyDto customer;
    String registryNumber;
    String fullNumber;
    String additionalAgreementNumber;
    String quantityConversionTable;
    boolean active;
    List<OilTypeDto> oilTypes;
    List<ContractPositionDto> positions;

    public String getDocumentNumber() {
        return StringUtils.isBlank(additionalAgreementNumber)
                ? registryNumber
                : String.format("%s (ДС %s)", registryNumber, additionalAgreementNumber);
    }
}
