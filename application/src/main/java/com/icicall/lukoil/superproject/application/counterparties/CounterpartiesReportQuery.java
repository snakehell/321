package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyReportDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface CounterpartiesReportQuery {
    List<CounterpartyReportDto> perform(@NonNull CounterpartySearchCriteria searchCriteria);
}
