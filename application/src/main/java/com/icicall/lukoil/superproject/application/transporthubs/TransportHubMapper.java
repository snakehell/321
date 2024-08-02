package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubDto;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = TransportHubUnitMapper.class)
public abstract class TransportHubMapper extends AbstractEntityMapper<TransportHub, TransportHubDto, UUID>
        implements DtoMapper<TransportHub, TransportHubDto> {

    @Override
    protected TransportHub newInstance() {
        return new TransportHub();
    }
}
