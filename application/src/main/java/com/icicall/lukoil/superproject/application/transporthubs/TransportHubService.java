package com.icicall.lukoil.superproject.application.transporthubs;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.transporthubs.TransportationRouteNodeData;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubReportDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportHubService {
    TransportHubs transportHubs;
    TransportHubsReportQuery transportHubsReportQuery;
    TransportHubMapper mapper;
    RouteNodeMapper routeNodeMapper;

    public Optional<RouteNode> findTransshipmentUnitFor(@NonNull RouteNode arrivalPoint,
                                                        @NonNull String transshipmentShipmentConditionCode,
                                                        @NonNull CargoType cargoType) {

        return transportHubs.findTransshipmentUnitFor(arrivalPoint.getId(),
                transshipmentShipmentConditionCode,
                cargoType.name());
    }

    public Optional<RouteNodeDto> findTransshipmentUnitFor(
            @NonNull RouteNodeDto arrivalPoint,
            @NonNull String transshipmentShipmentConditionCode,
            @NonNull com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType) {

        return transportHubs.findTransshipmentUnitFor(arrivalPoint.getId(),
                        transshipmentShipmentConditionCode,
                        cargoType.name())
                .map(routeNodeMapper::mapToDto);
    }

    public List<RouteNodeDto> findTransshipmentUnitsFor(
            @NonNull RouteNodeDto arrivalPoint,
            String transshipmentShipmentConditionCode,
            @NonNull com.icicall.lukoil.superproject.common.web.cargomovement.CargoType cargoType) {
        return transportHubs.findTransshipmentUnitsFor(arrivalPoint.getId(),
                        transshipmentShipmentConditionCode,
                        cargoType.name())
                .stream()
                .map(routeNodeMapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<RouteNode> findTransshipmentUnitsFor(@NonNull RouteNode arrivalPoint,
                                                     String transshipmentShipmentConditionCode,
                                                     @NonNull CargoType cargoType) {
        return transportHubs.findTransshipmentUnitsFor(arrivalPoint.getId(),
                transshipmentShipmentConditionCode,
                cargoType.name());
    }

    public Set<TransportationRouteNodeData> findTransportRouteNodes(@NonNull Collection<UUID> routeNodesIds) {
        return transportHubs.findTransportRouteNodes(routeNodesIds);
    }

    public Collection<RouteNode> findAllTransshipmentUnitsFor(@NonNull RouteNode routeNode,
                                                              @NonNull CargoType cargoType) {
        return transportHubs.findTransshipmentUnitsFor(routeNode.getId(), null, cargoType.name());
    }

    public List<TransportHubReportDto> getReports(@NonNull TransportHubsSearchCriteria searchCriteria) {
        return transportHubsReportQuery.perform(searchCriteria);
    }

    public TransportHubDto get(UUID id) {
        return mapper.mapToDto(transportHubs.get(id));
    }

    @Transactional
    public TransportHub save(TransportHubDto transportHubDto) {
        return transportHubs.add(mapper.mapToEntity(transportHubDto));
    }
}
