package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class ConvertTankerLoadToTankerLoadDtoStrategy implements ConvertEntityToRequestDtoStrategy
        <Collection<Tankerload>, Collection<TankerloadDto>> {


    @Override
    public Collection<TankerloadDto> convert(Collection<Tankerload> entity,
                                             ExportResult.Builder exportResult) {

        return entity.stream()
                .map(t -> {
                    TankerloadDto exportDto = new TankerloadDto();
                    exportDto.setId(t.getId());
                    exportDto.setDeparturePointCode(extractField(t.getDeparturePoint(), RouteNode::getCode));
                    exportDto.setTankerId(t.getTanker().getId().toString());
                    exportDto.setShippingDateSince(t.getShippingDateSince());
                    exportDto.setShippingDateTill(t.getShippingDateTill());
                    exportDto.setDeleted(t.isDeleted());
                    exportDto.setPositions(t.getTankerloadPositions()
                            .stream()
                            .map(pos -> {
                                TankerLoadPositionDto positionExportDto = new TankerLoadPositionDto();
                                positionExportDto.setId(pos.getId());
                                positionExportDto.setMaterialCode(
                                        extractField(pos.getMaterial(), MaterialTechnicalResource::getCode));
                                positionExportDto.setNetVolume(pos.getNetVolume());
                                return positionExportDto;
                            })
                            .collect(Collectors.toList()));
                    return exportDto;
                })
                .collect(Collectors.toList());
    }
}
