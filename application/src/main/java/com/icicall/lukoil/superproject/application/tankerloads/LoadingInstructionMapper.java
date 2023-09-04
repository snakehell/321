package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        CounterpartyMapper.class,
        CargoAcceptanceTypeMapper.class,
        NotifyPartyMapper.class
})
public abstract class LoadingInstructionMapper
        extends AbstractEntityMapper<LoadingInstruction, LoadingInstructionDto, UUID>
        implements DtoMapper<LoadingInstruction, LoadingInstructionDto> {

    @Override
    protected LoadingInstruction newInstance() {
        return new LoadingInstruction();
    }
}
