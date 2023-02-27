package com.icicall.lukoil.superproject.integration.routenodes;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeMergeStrategy implements DtoMergeStrategy<RouteNodeDto, RouteNode> {

    @Override
    public void merge(RouteNodeDto dto, RouteNode entity, Status.Builder<RouteNode> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setKnote(dto.getKnote());
        entity.setRailwayName(dto.getRailwayName());
        entity.setActive(isActive(dto.getActive()));
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
