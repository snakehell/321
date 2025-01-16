package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class ConvertTankerLoadToTankerLoadDtoStrategy
        implements ConvertEntityToRequestDtoStrategy<Tankerload, TankerloadDto> {


    @Override
    public TankerloadDto convert(Tankerload entity, ExportResult.Builder exportResult) {

        TankerloadDto exportDto = new TankerloadDto();
        exportDto.setId(entity.getId());
        exportDto.setDeparturePointCode(extractField(entity.getDeparturePoint(), RouteNode::getCode));
        exportDto.setTankerId(entity.getTanker().getId().toString());
        exportDto.setShippingDateSince(entity.getShippingDateSince());
        exportDto.setShippingDateTill(entity.getShippingDateTill());
        exportDto.setDeleted(entity.isDeleted());
        exportDto.setPositions(entity.getTankerloadPositions()
                .stream()
                .filter(position -> !position.isDeleted())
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
    }
}
