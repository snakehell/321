package com.icicall.lukoil.superproject.integration.tankerloadpositions;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.tankerloads.Tankerload;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class ConvertTankerLoadToTankerLoadDtoStrategy
        implements ConvertEntityToRequestDtoStrategy<Tankerload, TankerloadDto> {


    @Override
    public TankerloadDto convert(Tankerload entity, ExportResult.Builder exportResult) {

        TankerloadDto exportDto = new TankerloadDto();
        exportDto.setId(entity.getId());
        exportDto.setDeparturePointCode(extractField(entity.getDeparturePoint(), RouteNode::getCode));
        exportDto.setTankerId(entity.getTanker().getId().toString());

        if (entity.getShipmentCondition().getCode().equals(RIVER)) {
            exportDto.setShippingDateSince(entity.getShippingDate());
            exportDto.setShippingDateTill(entity.getShippingDate());
        } else {
            exportDto.setShippingDateSince(entity.getShippingDateSince() != null
                    ? entity.getShippingDateSince()
                    : entity.getPlanBatchSince().atDay(1));
            exportDto.setShippingDateTill(entity.getShippingDateTill() != null
                    ? entity.getShippingDateTill()
                    : entity.getPlanBatchTill().atEndOfMonth());
        }

        exportDto.setShipmentConditionCode(entity.getShipmentCondition().getCode());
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
