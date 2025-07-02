package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.contracts.ContractContentDto;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class PlannedOrderTransportationContract implements ContractContentDto {

    /**
     * Реестровый номер договора.
     */
    String registryNumber;

    /**
     * Полный номер договора.
     */
    String fullNumber;

    /**
     * Номер доп соглашения.
     */
    String additionalAgreementNumber;

    /**
     * Дата создания.
     */
    LocalDate creationDate;
}
