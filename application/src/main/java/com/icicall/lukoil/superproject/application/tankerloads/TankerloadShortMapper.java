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
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
public abstract class TankerloadShortMapper extends AbstractEntityMapper<Tankerload, TankerloadDto, UUID>
        implements DtoMapper<Tankerload, TankerloadDto> {

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    public abstract TankerloadDto mapToDto(Tankerload tankerload);

    @Override
    @FullMapping
    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    public abstract Tankerload mapToEntity(TankerloadDto tankerloadDto);
}
