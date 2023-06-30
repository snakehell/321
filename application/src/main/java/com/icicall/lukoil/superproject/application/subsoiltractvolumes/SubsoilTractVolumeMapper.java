package com.icicall.lukoil.superproject.application.subsoiltractvolumes;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractMapper;
import com.icicall.lukoil.superproject.common.web.subsoiltractvolumes.SubsoilTractVolumeDto;
import com.icicall.lukoil.superproject.domain.main.planbatches.SubsoilTractVolume;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = SubsoilTractMapper.class)
public abstract class SubsoilTractVolumeMapper
        extends AbstractEntityMapper<SubsoilTractVolume, SubsoilTractVolumeDto, UUID>
        implements DtoMapper<SubsoilTractVolume, SubsoilTractVolumeDto> {

    @Override
    protected SubsoilTractVolume newInstance() {
        return new SubsoilTractVolume();
    }
}
