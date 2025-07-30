package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.countries.CountryMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyHistoryDto;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Mapper(uses = {RouteNodeMapper.class, CountryMapper.class, CounterpartyHistoryMapper.class})
public abstract class CounterpartyMapper
        extends AbstractEntityMapper<Counterparty, CounterpartyDto, UUID>
        implements DtoMapper<Counterparty, CounterpartyDto> {

    @Override
    @FullMapping
    @Mapping(target = "histories", ignore = true)
    public abstract Counterparty mapToEntity(CounterpartyDto dto);

    @AfterMapping
    protected CounterpartyDto sortHistories(
            @MappingTarget CounterpartyDto.CounterpartyDtoBuilder counterpartyDtoBuilder) {
        CounterpartyDto counterpartyDto = counterpartyDtoBuilder.build();

        counterpartyDto.getHistories()
                .sort(comparing(CounterpartyHistoryDto::getStartDate, nullsLast(reverseOrder()))
                        .thenComparing(CounterpartyHistoryDto::getEndDate, nullsLast(naturalOrder()))
                        .thenComparing(CounterpartyHistoryDto::getName, nullsLast(naturalOrder())));
        return counterpartyDto;
    }
}
