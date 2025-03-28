package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        PlanBatchMapper.class,
        ContractMapper.class,
        TankerloadShortMapper.class,
        LoadingInstructionShortMapper.class,
        MaterialTechnicalResourceNodeMapper.class
})
public abstract class TankerloadPositionTransshipmentActPositionMapper
        extends AbstractEntityMapper<TankerloadPosition, TankerloadPositionDto, UUID>
        implements DtoMapper<TankerloadPosition, TankerloadPositionDto> {

    @Override
    @FullMapping
    @Mapping(target = "tankerload", ignore = true)
    public abstract TankerloadPosition mapToEntity(TankerloadPositionDto tankerloadPositionDto);

    @Mapping(target = "planBatch", ignore = true)
    public abstract TankerloadPositionDto mapToDto(TankerloadPosition entity);
}
