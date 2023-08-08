package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {RouteNodeMapper.class})
public abstract class CounterpartyMapper
        extends AbstractEntityMapper<Counterparty, CounterpartyDto, UUID>
        implements DtoMapper<Counterparty, CounterpartyDto> {
    @Override
    protected Counterparty newInstance() {
        return new Counterparty();
    }
}
