package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(uses = {
        PlanBatchMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        LoadingInstructionMapper.class,
        UnloadPointMapper.class,
        TankerloadCommentMapper.class,
        ContractMapper.class,
        MaterialTechnicalResourceNodeMapper.class
})
public abstract class TankerloadMapper extends AbstractEntityMapper<Tankerload, TankerloadDto, UUID>
        implements DtoMapper<Tankerload, TankerloadDto> {

    @Override
    @FullMapping
    @Mapping(target = "tankerloadComments", qualifiedBy = FullMapping.class)
    @Mapping(target = "loadingInstructions", qualifiedBy = FullMapping.class)
    public abstract Tankerload mapToEntity(TankerloadDto dto);

    @Mapping(target = "tankerload", ignore = true)
    protected abstract TankerloadPositionDto tankerloadPositionToTankerloadPositionDto(
            TankerloadPosition tankerloadPosition);

    @Mapping(target = "tankerload", ignore = true)
    @Mapping(target = "loadingInstruction", qualifiedBy = FullMapping.class)
    protected abstract TankerloadPosition tankerloadPositionDtoToTankerloadPosition(
            TankerloadPositionDto tankerloadPositionDto);

    @AfterMapping
    protected TankerloadDto bind(@MappingTarget TankerloadDto.TankerloadDtoBuilder builder) {
        TankerloadDto tankerloadDto = builder.build();
        tankerloadDto.getLoadingInstructions()
                .forEach(p -> p.setTankerload(tankerloadDto));
        return tankerloadDto;
    }

    @AfterMapping
    protected Tankerload bind(@MappingTarget Tankerload tankerload) {
        tankerload.getLoadingInstructions()
                .forEach(p -> p.setTankerload(tankerload));
        tankerload.getTankerloadComments()
                .forEach(p -> p.setTankerload(tankerload));
        return tankerload;
    }
}
