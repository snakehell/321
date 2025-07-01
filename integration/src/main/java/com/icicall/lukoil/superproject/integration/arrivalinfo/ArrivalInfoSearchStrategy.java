package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivaInfoForUpdateQuery;
import com.icicall.lukoil.superproject.domain.main.utils.ArrivalInfoContent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoSearchStrategy implements
        EntitySearchStrategy<ArrivalInfoDto, Collection<ArrivalInfoContent>> {
    ArrivaInfoForUpdateQuery arrivaInfoForUpdateQuery;

    @Override
    public Collection<ArrivalInfoContent> findCorrespondingEntity(
            ArrivalInfoDto dto,
            Status.Builder<Collection<ArrivalInfoContent>> status) {
        return arrivaInfoForUpdateQuery.perform(dto.getWaybillDate(),
                dto.getWaybillNumber(),
                dto.getVehicleNumber());
    }
}
