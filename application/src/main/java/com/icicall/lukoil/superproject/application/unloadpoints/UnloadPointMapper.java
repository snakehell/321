package com.icicall.lukoil.superproject.application.unloadpoints;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class UnloadPointMapper
        extends AbstractEntityMapper<UnloadPoint, UnloadPointDto, UUID>
        implements DtoMapper<UnloadPoint, UnloadPointDto> {

    @Override
    protected UnloadPoint newInstance() {
        return new UnloadPoint();
    }
}
