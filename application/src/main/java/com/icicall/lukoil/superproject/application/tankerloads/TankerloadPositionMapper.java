package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstruction;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        PlanBatchMapper.class
})
public abstract class TankerloadPositionMapper
        extends AbstractEntityMapper<TankerloadPosition, TankerloadPositionDto, UUID>
        implements DtoMapper<TankerloadPosition, TankerloadPositionDto> {

    @Override
    protected TankerloadPosition newInstance() {
        return new TankerloadPosition();
    }

    @Mapping(target = "planBatch", ignore = true)
    public abstract TankerloadPosition mapToEntity(TankerloadPositionDto dto);

    @Mapping(target = "addressee", ignore = true)
    @Mapping(target = "executive", ignore = true)
    public abstract LoadingInstructionDto loadingInstructionToLoadingInstructionDto(
            LoadingInstruction loadingInstruction);

    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "addressee", ignore = true)
    @Mapping(target = "executive", ignore = true)
    protected abstract LoadingInstruction loadingInstructionDtoToLoadingInstruction(
            LoadingInstructionDto loadingInstructionDto);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract Tankerload tankerloadDtoToTankerload(TankerloadDto tankerloadDto);

    @Mapping(target = "tankerloadPositions", ignore = true)
    @Mapping(target = "loadingInstructions", ignore = true)
    protected abstract TankerloadDto tankerloadToTankerloadDto(Tankerload tankerload);
}
