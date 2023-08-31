package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface ContractDataQuery {

    List<ContractDataDto> perform(@NotNull ContractSearchCriteria searchCriteria);
}
