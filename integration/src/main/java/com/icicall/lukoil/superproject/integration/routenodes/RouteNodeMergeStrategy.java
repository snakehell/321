package com.icicall.lukoil.superproject.integration.routenodes;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.integration.utils.KnotePrefix;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.util.StringUtils.hasText;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeMergeStrategy implements DtoMergeStrategy<RouteNodeDto, RouteNode> {

    @Override
    public void merge(RouteNodeDto dto, RouteNode entity, Status.Builder<RouteNode> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setKnote(dto.getKnote());
        entity.setRailwayName(dto.getRailwayName());
        entity.setActive(isActive(dto.getActive()));

        if (hasText(dto.getKnote())) {
            KnotePrefix.findByKnote(dto.getKnote())
                    .ifPresent(knotePrefix -> {
                        if (entity.getTransportationType() == null) {
                            entity.setTransportationType(knotePrefix.getTransportationType());
                        }

                        if (entity.getCargoType() == null) {
                            entity.setCargoType(knotePrefix.getCargoType());
                        }
                    });
        }
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
