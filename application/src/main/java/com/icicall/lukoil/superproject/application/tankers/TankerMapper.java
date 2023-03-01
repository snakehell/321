package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import org.mapstruct.Mapper;

@Mapper
public abstract class TankerMapper {
    abstract TankerDto mapToDto(Tanker entity);

    abstract Tanker mapToEntity(TankerDto dto);
}
