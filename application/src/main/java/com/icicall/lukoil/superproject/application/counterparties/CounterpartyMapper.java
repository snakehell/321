package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import org.mapstruct.Mapper;

@Mapper
public abstract class CounterpartyMapper {
    abstract CounterpartyDto mapToDto(Counterparty entity);

    abstract Counterparty mapToEntity(CounterpartyDto dto);
}
