package com.icicall.lukoil.superproject.integration.routenodes;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.util.StringUtils.hasText;
import static org.springframework.util.StringUtils.startsWithIgnoreCase;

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
            mergeTransportationType(entity);
            mergeCargoType(entity);
        }
    }

    private void mergeTransportationType(RouteNode entity) {
        if (entity.getTransportationType() == null) {
            TransportationType transportationType = TransportationType.findByKnote(entity.getKnote())
                    .orElse(null);

            entity.setTransportationType(transportationType);
        }
    }

    private void mergeCargoType(RouteNode entity) {
        if (entity.getCargoType() == null) {
            if (entity.getTransportationType() == TransportationType.PIPE) {
                String knote = entity.getKnote();

                if (startsWithIgnoreCase(knote, "TNP")) {
                    entity.setCargoType(CargoType.OIL_PRODUCT);
                } else if (startsWithIgnoreCase(knote, "T")) {
                    entity.setCargoType(CargoType.OIL);
                } else if (startsWithIgnoreCase(knote, "G")) {
                    entity.setCargoType(CargoType.GAS_CONDENSATE);
                }
            }
        }
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
