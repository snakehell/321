package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        PlanBatchMapper.class,
        LoadingInstructionMapper.class
})
public abstract class TankerloadPositionMapper
        extends AbstractEntityMapper<TankerloadPosition, TankerloadPositionDto, UUID>
        implements DtoMapper<TankerloadPosition, TankerloadPositionDto> {

    @Override
    protected TankerloadPosition newInstance() {
        return new TankerloadPosition();
    }

    @Mapping(target = "loadingInstruction", ignore = true)
    @Mapping(target = "tankerloadPositions", ignore = true)
    protected abstract Tankerload tankerloadDtoToTankerload(TankerloadDto tankerloadDto);
}
