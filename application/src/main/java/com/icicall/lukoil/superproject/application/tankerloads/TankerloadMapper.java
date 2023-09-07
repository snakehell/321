package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.amounts.AmountMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.tankers.TankerMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        PlanBatchMapper.class,
        RouteNodeMapper.class,
        CounterpartyMapper.class,
        TankerMapper.class,
        AmountMapper.class,
        LoadingInstructionMapper.class
})
public abstract class TankerloadMapper extends AbstractEntityMapper<Tankerload, TankerloadDto, UUID>
        implements DtoMapper<Tankerload, TankerloadDto> {

    @Override
    protected Tankerload newInstance() {
        return new Tankerload();
    }

    @Mapping(target = "tankerload", ignore = true)
    protected abstract TankerloadPositionDto tankerloadPositionToTankerloadPositionDto(
            TankerloadPosition tankerloadPosition);
}
