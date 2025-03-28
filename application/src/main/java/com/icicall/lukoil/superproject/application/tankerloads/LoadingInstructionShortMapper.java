package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.cargoacceptance.CargoAcceptanceTypeMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.freightconditions.FreightConditionsMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsMapper;
import com.icicall.lukoil.superproject.application.singningconditions.SigningConditionsMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        CounterpartyMapper.class,
        CargoAcceptanceTypeMapper.class,
        NotifyPartyMapper.class,
        LoadingInstructionUnloadPointMapper.class,
        ResponsiblePersonsMapper.class,
        FreightConditionsMapper.class,
        SigningConditionsMapper.class,
        LoadingInstructionBuyerRequirementMapper.class,
        LoadingInstructionDocumentMapper.class,
        LoadingInstructionUnloadPointMapper.class,
        TankerloadShortMapper.class
})
public abstract class LoadingInstructionShortMapper
        extends AbstractEntityMapper<LoadingInstruction, LoadingInstructionDto, UUID>
        implements DtoMapper<LoadingInstruction, LoadingInstructionDto> {

    @Mapping(target = "addressee", ignore = true)
    @Mapping(target = "executive", ignore = true)
    public abstract LoadingInstructionDto mapToDto(LoadingInstruction loadingInstruction);

    @Override
    @FullMapping
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "addressee", ignore = true)
    @Mapping(target = "executive", ignore = true)
    public abstract LoadingInstruction mapToEntity(LoadingInstructionDto loadingInstructionDto);
}
