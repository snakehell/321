package com.icicall.lukoil.superproject.integration.subsoiltracts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import org.springframework.stereotype.Component;

@Component
public class SubsoilTractMergeStrategy implements DtoMergeStrategy<SubsoilTractDto, SubsoilTract> {

    @Override
    public void merge(SubsoilTractDto dto, SubsoilTract entity, Status.Builder<SubsoilTract> status) {
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setFullDocName(dto.getFullDocName());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setRemark(dto.getRemark());
        entity.setShortName(dto.getShortName());
        entity.setBlocked(dto.isBlocked());
    }
}
