package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoForUpdateQuery;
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
    ArrivalInfoForUpdateQuery arrivalInfoForUpdateQuery;

    @Override
    public Collection<ArrivalInfoContent> findCorrespondingEntity(
            ArrivalInfoDto dto,
            Status.Builder<Collection<ArrivalInfoContent>> status) {
        return arrivalInfoForUpdateQuery.perform(dto.getWaybillDate(),
                dto.getWaybillNumber(),
                dto.getVehicleNumber());
    }
}
