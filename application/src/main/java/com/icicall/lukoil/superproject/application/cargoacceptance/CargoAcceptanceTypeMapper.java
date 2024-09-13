package com.icicall.lukoil.superproject.application.cargoacceptance;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.CargoAcceptanceType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class CargoAcceptanceTypeMapper
        extends AbstractEntityMapper<CargoAcceptanceType, CargoAcceptanceTypeDto, UUID>
        implements DtoMapper<CargoAcceptanceType, CargoAcceptanceTypeDto> {

    @Override
    protected CargoAcceptanceType newInstance() {
        return new CargoAcceptanceType();
    }
}
