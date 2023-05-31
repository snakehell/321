package com.icicall.lukoil.superproject.integration.tankers;

import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.stream.Collectors;

public class ConvertTankerToTankerDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<Tanker>, Collection<TankerDto>> {
    @Override
    public Collection<TankerDto> convert(Collection<Tanker> tankers, ExportResult.Builder exportResult) {
        return tankers.stream()
                .map(t -> {
                    TankerDto dto = new TankerDto();
                    dto.setCode(t.getId().toString());
                    dto.setDeleted(t.isDeleted());

                    if (t.getImo() != null) {
                        dto.setImo(t.getImo().toString());
                    }

                    dto.setNameRu(t.getName());
                    dto.setNameEn(t.getEnglishName());
                    dto.setOwner(t.getOwner());
                    dto.setLength(t.getLoa());
                    dto.setWidth(t.getBeam());
                    dto.setMaxCapacity(t.getDwt());
                    dto.setMaxDraught(t.getDraught());

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
