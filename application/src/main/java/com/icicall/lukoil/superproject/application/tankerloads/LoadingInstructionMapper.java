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
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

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
        LoadingInstructionUnloadPointMapper.class
})
public abstract class LoadingInstructionMapper
        extends AbstractEntityMapper<LoadingInstruction, LoadingInstructionDto, UUID>
        implements DtoMapper<LoadingInstruction, LoadingInstructionDto> {

    @Mapping(target = "tankerload", ignore = true)
    public abstract LoadingInstructionDto mapToDto(LoadingInstruction entity);

    @Override
    @FullMapping
    @Mapping(target = "tankerload", ignore = true)
    @Mapping(target = "buyerRequirements", qualifiedBy = FullMapping.class)
    @Mapping(target = "documents", qualifiedBy = FullMapping.class)
    @Mapping(target = "unloadPoints", qualifiedBy = FullMapping.class)
    public abstract LoadingInstruction mapToEntity(LoadingInstructionDto dto);

    @AfterMapping
    protected LoadingInstruction bind(@MappingTarget LoadingInstruction loadingInstruction) {
        loadingInstruction.getUnloadPoints()
                .forEach(p -> p.setLoadingInstruction(loadingInstruction));
        loadingInstruction.getBuyerRequirements()
                .forEach(b -> b.setLoadingInstruction(loadingInstruction));
        return loadingInstruction;
    }
}
