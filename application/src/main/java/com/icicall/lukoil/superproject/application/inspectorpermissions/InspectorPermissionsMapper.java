package com.icicall.lukoil.superproject.application.inspectorpermissions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionDto;
import com.icicall.lukoil.superproject.domain.main.inspectorpermissions.InspectorPermission;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        CounterpartyMapper.class,
        RouteNodeMapper.class,
        ContractMapper.class,
        MaterialTechnicalResourceNodeMapper.class})
public abstract class InspectorPermissionsMapper
        extends AbstractEntityMapper<InspectorPermission, InspectorPermissionDto, UUID>
        implements DtoMapper<InspectorPermission, InspectorPermissionDto> {

    @Override
    protected InspectorPermission newInstance() {
        return new InspectorPermission();
    }
}
