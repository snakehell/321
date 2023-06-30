package com.icicall.lukoil.superproject.application.subsoillicences;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.subsoillicences.SubsoilLicenceDto;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper (uses = CounterpartyMapper.class)
public abstract class SubsoilLicenceMapper extends AbstractEntityMapper<SubsoilLicence, SubsoilLicenceDto, UUID>
        implements DtoMapper<SubsoilLicence, SubsoilLicenceDto> {

    @Override
    protected SubsoilLicence newInstance() {
        return new SubsoilLicence();
    }
}
