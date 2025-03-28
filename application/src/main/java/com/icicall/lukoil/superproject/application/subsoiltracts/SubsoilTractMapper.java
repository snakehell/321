package com.icicall.lukoil.superproject.application.subsoiltracts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.subsoillicences.SubsoilLicenceMapper;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = SubsoilLicenceMapper.class)
public abstract class SubsoilTractMapper extends AbstractEntityMapper<SubsoilTract, SubsoilTractDto, UUID>
        implements DtoMapper<SubsoilTract, SubsoilTractDto> {

    @Override
    @FullMapping
    @Mapping(target = "subsoilLicences", qualifiedBy = FullMapping.class)
    public abstract SubsoilTract mapToEntity(SubsoilTractDto dto);
}
