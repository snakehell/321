package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.AfterMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Mapper(uses = {ProducerRouteNodeCopyStrategy.class, SettingSalesPlaceCopyStrategy.class})
public abstract class SettingCopyStrategy implements CopyStrategy<SettingDto> {

    @CopyAsNew
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "producerRouteNodes", qualifiedBy = CopyAsNew.class)
    @Mapping(target = "groupedSalesPlaces", qualifiedBy = CopyAsNew.class)
    public abstract SettingDto copyAsNew(SettingDto source);

    public SettingDto copy(SettingDto setting, List<CargoFlowDto> cargoFlows) {
        SettingDto newSetting = SettingDto.builder()
                .sortNumber(setting.getSortNumber())
                .product(setting.getProduct())
                .producerRouteNodes(copyValidProducerRouteNodes(setting, cargoFlows))
                .groupedSalesPlaces(copyValidSalesPlaces(setting, cargoFlows))
                .showSalesPlaces(setting.isShowSalesPlaces())
                .build();

        newSetting.updateSelectedAllSalesPlaces();
        newSetting.updateSelectedAllProducerRouteNodes();
        resolveProducerRouteNode(newSetting);

        return newSetting;
    }

    @CopyAsNew
    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, qualifiedBy = CopyAsNew.class)
    abstract List<ProducerRouteNodeDto> copyProducerRouteNodesAsNew(List<ProducerRouteNodeDto> producerRouteNodes);

    @CopyAsNew
    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT, qualifiedBy = CopyAsNew.class)
    abstract List<SettingSalesPlaceDto> copyGroupedSalesPlacesAsNew(List<SettingSalesPlaceDto> groupedSalesPlaces);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<ProducerRouteNodeDto> copyProducerRouteNodes(List<ProducerRouteNodeDto> producerRouteNodes);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    abstract List<SettingSalesPlaceDto> copyGroupedSalesPlaces(List<SettingSalesPlaceDto> groupedSalesPlaces);

    @AfterMapping
    protected SettingDto resolveProducerRouteNode(@MappingTarget SettingDto.SettingDtoBuilder settingDtoBuilder) {
        SettingDto setting = settingDtoBuilder.build();
        return resolveProducerRouteNode(setting);
    }

    private SettingDto resolveProducerRouteNode(SettingDto setting) {
        setting.getGroupedSalesPlaces()
                .forEach(salesPlace -> {
                    if (salesPlace.getProducerRouteNode() != null) {
                        findProducerRouteNode(setting, salesPlace.getProducerRouteNode())
                                .ifPresent(salesPlace::setProducerRouteNode);
                    }
                });

        return setting;
    }

    private Optional<ProducerRouteNodeDto> findProducerRouteNode(SettingDto setting,
                                                                 ProducerRouteNodeDto producerRouteNode) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(p -> p.equals(producerRouteNode))
                .findFirst();
    }

    private List<ProducerRouteNodeDto> copyValidProducerRouteNodes(SettingDto setting, List<CargoFlowDto> cargoFlows) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(p -> existsInCargoFlows(p, cargoFlows))
                .map(Mappers.getMapper(ProducerRouteNodeCopyStrategy.class)::copyAsNew)
                .collect(Collectors.toList());
    }

    private List<SettingSalesPlaceDto> copyValidSalesPlaces(SettingDto setting, List<CargoFlowDto> cargoFlows) {
        return setting.getGroupedSalesPlaces()
                .stream()
                .filter(s -> existsInCargoFlows(s, setting.getProducerRouteNodes(), cargoFlows))
                .map(Mappers.getMapper(SettingSalesPlaceCopyStrategy.class)::copyAsNew)
                .collect(Collectors.toList());
    }

    private boolean existsInCargoFlows(ProducerRouteNodeDto producerRouteNode, List<CargoFlowDto> cargoFlows) {
        return cargoFlows.stream()
                .anyMatch(c -> Objects.equals(producerRouteNode.getProducer(), c.getProducer())
                        && Objects.equals(producerRouteNode.getDeparturePoint(), c.getDeparturePoint()));
    }

    private boolean existsInCargoFlows(SettingSalesPlaceDto salesPlace,
                                       List<ProducerRouteNodeDto> producerRouteNodes,
                                       List<CargoFlowDto> cargoFlows) {
        return cargoFlows.stream()
                .filter(c -> existsProducerRouteNode(c, producerRouteNodes))
                .anyMatch(c -> Objects.equals(salesPlace.getSalesPlace(), c.getSalesPlace()));
    }

    private boolean existsProducerRouteNode(CargoFlowDto cargoFlow,
                                            List<ProducerRouteNodeDto> producerRouteNodes) {
        return producerRouteNodes.stream()
                .anyMatch(p -> Objects.equals(cargoFlow.getProducer(), p.getProducer())
                        && Objects.equals(cargoFlow.getDeparturePoint(), p.getDeparturePoint()));
    }
}
