package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeMapper;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Collection;
import java.util.UUID;

@Mapper(uses = {ContractPositionMapper.class, OilTypeMapper.class, CounterpartyMapper.class})
public abstract class ContractMapper extends AbstractEntityMapper<Contract, ContractDto, UUID>
        implements DtoMapper<Contract, ContractDto> {
    @Mapping(target = "contractType", source = "type")
    @Mapping(target = "active", source = "positions", qualifiedByName = "extractActiveSign")
    public abstract ContractDto mapToDto(Contract entity);

    @Named("extractActiveSign")
    boolean extractActiveSign(Collection<ContractPosition> positions) {
        if (positions == null || positions.isEmpty()) {
            return true;
        }
        return !positions.stream()
                .allMatch(ContractPosition::isDeleted);
    }

    @Override
    protected Contract newInstance() {
        return new Contract();
    }
}
