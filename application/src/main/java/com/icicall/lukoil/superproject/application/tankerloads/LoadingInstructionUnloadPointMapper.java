package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionUnloadPoint;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = UnloadPointMapper.class)
public abstract class LoadingInstructionUnloadPointMapper
        extends AbstractEntityMapper<LoadingInstructionUnloadPoint, LoadingInstructionUnloadPointDto, UUID>
        implements DtoMapper<LoadingInstructionUnloadPoint, LoadingInstructionUnloadPointDto> {

    @Override
    protected LoadingInstructionUnloadPoint newInstance() {
        return new LoadingInstructionUnloadPoint();
    }
}
