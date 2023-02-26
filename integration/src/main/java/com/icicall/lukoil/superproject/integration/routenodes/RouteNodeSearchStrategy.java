package com.icicall.lukoil.superproject.integration.routenodes;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeSearchStrategy implements EntitySearchStrategy<RouteNodeDto, RouteNode> {
    RouteNodeService service;

    @Override
    public RouteNode findCorrespondingEntity(RouteNodeDto dto, Status.Builder<RouteNode> status) {
        return service.findByCode(dto.getCode())
                .orElse(null);
    }
}
