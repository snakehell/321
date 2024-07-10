package com.icicall.lukoil.superproject.application.inspectorpermissions;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InspectorPermissionsService {

    InspectorPermissions inspectorPermissions;
    InspectorPermissionsMapper mapper;

    public List<InspectorPermissionDto> getAll(@NonNull InspectorPermissionsSearchCriteria searchCriteria) {
        return inspectorPermissions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public InspectorPermissionDto get(@NonNull UUID id) {
        return mapper.mapToDto(inspectorPermissions.get(id));
    }

    @Transactional
    public RequestResult<InspectorPermissionDto> save(InspectorPermissionDto inspectorPermission) {
        if (isExistsSimilarPermissions(inspectorPermission)) {
            return RequestResult.buildFailureRequestResult(inspectorPermission,
                    "similarPermissionsAlreadyExistForThisPeriod");
        }

        inspectorPermissions.add(mapper.mapToEntity(inspectorPermission));

        return RequestResult.buildSuccessRequestResult(inspectorPermission);
    }

    public boolean isActMatchForPermissions(TransshipmentActDto act, String userCompanyId) {
        List<UUID> producersId = new ArrayList<>();
        List<UUID> shipmentsId = new ArrayList<>();

        fillProducersAndShipmentsForPermission(producersId, shipmentsId, act);

        return isActMatchForPermissions(
                extractField(act.getDestinationPoint(), RouteNodeDto::getId),
                act.getDate(),
                act.getMaterial().getId(),
                CargoType.valueOf(act.getCargoType().name()),
                producersId,
                shipmentsId,
                userCompanyId);
    }

    public boolean isActMatchForPermissions(UUID portId,
                                            LocalDate date,
                                            UUID productId,
                                            CargoType cargoType,
                                            List<UUID> producersId,
                                            List<UUID> shipmentsId,
                                            String userCompanyId) {
        InspectorPermissionActSearchCriteria searchCriteria = InspectorPermissionActSearchCriteria.builder()
                .portId(portId)
                .date(date)
                .productId(productId)
                .cargoType(com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.valueOf(cargoType.name()))
                .producersId(producersId)
                .shipmentsId(shipmentsId)
                .userCompanyId(userCompanyId)
                .build();

        return inspectorPermissions.isActMatchForPermissions(searchCriteria);
    }

    public boolean isExistsSimilarPermissions(InspectorPermissionDto inspectorPermission) {
        InspectorPermissionsSearchCriteria.InspectorPermissionsSearchCriteriaBuilder criteriaBuilder
                = InspectorPermissionsSearchCriteria.builder()
                .inspectorId(inspectorPermission.getInspector().getId())
                .portId(inspectorPermission.getPort().getId())
                .contractId(inspectorPermission.getContract().getId())
                .producerId(inspectorPermission.getProducer().getId())
                .validityPeriodSince(inspectorPermission.getValidityPeriodSince())
                .validityPeriodTill(inspectorPermission.getValidityPeriodTill());

        if (inspectorPermission.getProduct() != null) {
            criteriaBuilder.productId(inspectorPermission.getProduct().getId());
        }

        if (inspectorPermission.getId() != null) {
            criteriaBuilder.permissionsIdExclude(inspectorPermission.getId());
        }

        InspectorPermissionsSearchCriteria searchCriteria = criteriaBuilder.build();

        return inspectorPermissions.isExistsSimilarPermissions(searchCriteria);
    }

    @Transactional
    public void remove(InspectorPermissionDto inspectorPermission) {
        inspectorPermissions.remove(mapper.mapToEntity(inspectorPermission));
    }

    private void fillProducersAndShipmentsForPermission(List<UUID> producersId,
                                                        List<UUID> shipmentsId,
                                                        TransshipmentActDto act) {
        act.getPositions()
                .stream()
                .forEach(pos -> {
                    if (pos.getShipment() != null) {
                        shipmentsId.add(pos.getShipment().getId());
                        producersId.add(pos.getShipment().getRefinery().getId());
                    } else if (pos.getPlanBatch() != null && pos.getPlanBatch().getProducer() != null) {
                        producersId.add(pos.getPlanBatch().getProducer().getId());
                    } else if (pos.getInventoryPositionSurplus() != null) {
                        producersId.add(pos.getInventoryPositionSurplus().getRefinery().getId());
                    }
                });
    }
}
