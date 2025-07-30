package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyHistoryDto;
import com.icicall.lukoil.superproject.domain.main.counterparties.CounterpartyHistory;
import org.mapstruct.Mapper;

@Mapper
public abstract class CounterpartyHistoryMapper implements DtoMapper<CounterpartyHistory, CounterpartyHistoryDto> {
}
