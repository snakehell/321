package com.icicall.lukoil.superproject.application.downloadreports.contractenforcement;

import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.contractenforcement.ContractEnforcementSearchCriteria;
import lombok.NonNull;

public interface ContractEnforcementPrintedFormQuery {
    ContractEnforcementPrintedForm perform(@NonNull ContractEnforcementSearchCriteria searchCriteria);
}
