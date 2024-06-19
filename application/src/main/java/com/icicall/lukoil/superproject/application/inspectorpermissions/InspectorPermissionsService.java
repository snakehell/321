package com.icicall.lukoil.superproject.application.inspectorpermissions;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InspectorPermissionsService {

    InspectorPermissions inspectorPermissions;
    InspectorPermissionsMapper mapper;
    TransshipmentActMapper actMapper;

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
        return inspectorPermissions.isActMatchForPermissions(actMapper.mapToEntity(act),
                userCompanyId,
                act.getCargoType());
    }

    public boolean isActMatchForPermissions(TransshipmentAct act, String userCompanyId) {
        return inspectorPermissions.isActMatchForPermissions(act,
                userCompanyId,
                CargoType.OIL_PRODUCT);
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
}
