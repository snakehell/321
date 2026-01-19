package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.ProducerRouteNode;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.findMatchingItem;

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

    @AfterMapping
    protected Setting resolveProducerRouteNode(@MappingTarget Setting setting) {
        setting.getGroupedSalesPlaces()
                .forEach(salesPlace -> Optional.ofNullable(salesPlace.getProducerRouteNode())
                        .flatMap(producerRouteNode -> findMatchingItem(setting,
                                Setting::getProducerRouteNodes,
                                p -> Objects.equals(extractField(p, ProducerRouteNode::getProducer),
                                            extractField(producerRouteNode, ProducerRouteNode::getProducer))
                                        && Objects.equals(extractField(p, ProducerRouteNode::getDeparturePoint),
                                            extractField(producerRouteNode, ProducerRouteNode::getDeparturePoint))))
                        .ifPresent(salesPlace::setProducerRouteNode));

        return setting;
    }

    @AfterMapping
    protected SettingDto resolveProducerRouteNodeDto(@MappingTarget SettingDto.SettingDtoBuilder settingDtoBuilder) {
        SettingDto settingDto = settingDtoBuilder.build();
        settingDto.getGroupedSalesPlaces()
                .forEach(salesPlace -> Optional.ofNullable(salesPlace.getProducerRouteNode())
                        .flatMap(producerRouteNodeDto -> findMatchingItem(settingDto,
                                SettingDto::getProducerRouteNodes,
                                p -> p.equals(producerRouteNodeDto)))
                        .ifPresent(salesPlace::setProducerRouteNode));

        return settingDto;
    }
}
