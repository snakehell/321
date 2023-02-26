package com.icicall.lukoil.superproject.integration.supplydirections;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyDirectionMergeStrategy implements DtoMergeStrategy<SupplyDirectionDto, SupplyDirection> {

    @Override
    public void merge(SupplyDirectionDto dto, SupplyDirection entity, Status.Builder<SupplyDirection> status) {
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setActive(isActive(dto.getActive()));
    }

    /**
     * Конвертирует признак активности приходящий из SCM для SUPER.
     */
    private boolean isActive(Boolean active) {
        return active == null || active;
    }
}
