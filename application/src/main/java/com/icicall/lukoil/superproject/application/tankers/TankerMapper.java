package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.tankertypes.TankerSubSubTypeMapper;
import com.icicall.lukoil.superproject.application.tankertypes.TankerSubTypeMapper;
import com.icicall.lukoil.superproject.application.tankertypes.TankerTypeMapper;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import org.mapstruct.Mapper;

@Mapper(uses = {
        TankerTypeMapper.class,
        TankerSubTypeMapper.class,
        TankerSubSubTypeMapper.class,
        TankerNameMapper.class})
public abstract class TankerMapper extends AbstractEntityMapper<Tanker, TankerDto, Integer>
        implements DtoMapper<Tanker, TankerDto> {
    @Override
    protected Tanker newInstance() {
        return new Tanker();
    }
}
