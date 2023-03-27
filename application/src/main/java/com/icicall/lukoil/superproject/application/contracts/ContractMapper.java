package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeMapper;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collection;

@Mapper(uses = {ContractPositionMapper.class, OilTypeMapper.class, CounterpartyMapper.class})
public abstract class ContractMapper {
    @Mapping(target = "contractType", source = "type")
    @Mapping(target = "active", source = "positions", qualifiedByName = "extractActiveSign")
    abstract ContractDto mapToDto(Contract entity);

    @Named("extractActiveSign")
    boolean extractActiveSign(Collection<ContractPosition> positions) {
        if (positions == null || positions.isEmpty()) {
            return true;
        }
        return !positions.stream()
                .allMatch(ContractPosition::isDeleted);
    }
}
