package com.icicall.lukoil.superproject.integration.tankers;

import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.Comparator;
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

                    TankerName activeTankerName = getActiveTankerName(t);
                    dto.setNameRu(activeTankerName.getName());
                    dto.setNameEn(activeTankerName.getEnglishName());

                    dto.setOwner(t.getOwner());
                    dto.setLength(t.getLoa());
                    dto.setWidth(t.getBeam());
                    dto.setMaxCapacity(t.getDwt());
                    dto.setMaxDraught(t.getDraught());

                    return dto;
                })
                .collect(Collectors.toList());
    }

    private TankerName getActiveTankerName(Tanker tanker) {
        return tanker.getTankerNames()
                .stream()
                .max(Comparator.comparing(TankerName::getSinceDate))
                .orElseThrow(() -> new IllegalStateException("Empty tanker names collection"));
    }
}
