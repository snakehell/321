package com.icicall.lukoil.superproject.application.inspectorpermissions;

import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.inspectorpermissions.InspectorPermission;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface InspectorPermissions {

    List<InspectorPermission> getAll(@NonNull InspectorPermissionsSearchCriteria searchCriteria);

    InspectorPermission get(@NonNull UUID id);

    boolean isExistsSimilarPermissions(@NonNull InspectorPermissionsSearchCriteria searchCriteria);

    boolean isActMatchForPermissions(@NonNull InspectorPermissionActSearchCriteria searchCriteria,
                                     @NonNull String userCompanyId);

    void add(InspectorPermission inspectorPermission);

    void remove(InspectorPermission inspectorPermission);
}
