package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(uses = {
        MaterialTechnicalResourceNodeMapper.class,
        ProducerRouteNodeMapper.class,
        SettingSalesPlaceMapper.class})
public abstract class SettingMapper extends AbstractEntityMapper<Setting, SettingDto, UUID>
        implements DtoMapper<Setting, SettingDto> {
    @Override
    @FullMapping
    @Mapping(target = "producerRouteNodes", qualifiedBy = FullMapping.class)
    @Mapping(target = "groupedSalesPlaces", qualifiedBy = FullMapping.class)
    public abstract Setting mapToEntity(SettingDto dto);
}
