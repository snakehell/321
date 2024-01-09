package com.icicall.lukoil.superproject.integration.transportationorders.routetelegrams;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderFieldMapper;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertTransportationOrderToRouteTelegramDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<TransportationOrder>, Collection<RouteTelegramDto>> {
    TransportationOrderFieldMapper fieldMapper;

    @Override
    public Collection<RouteTelegramDto> convert(
            Collection<TransportationOrder> transportationOrders, ExportResult.Builder exportResult) {
        return transportationOrders.stream()
                .map(t -> {
                    RouteTelegramDto dto = new RouteTelegramDto();

                    dto.setId(t.getId().toString());
                    dto.setNumber(t.getRouteTelegramNumber());
                    dto.setDate(t.getRouteTelegramDate());
                    dto.setPaymentAssignmentNumber(t.getPaymentAssignmentNumber());
                    dto.setPaymentAssignmentDate(t.getPaymentAssignmentDate());
                    dto.setPlanBatchNumber(t.getPlanBatch().getId().toString());
                    dto.setMaterialCode(t.getMaterial().getCode());
                    dto.setQuantityIn(fieldMapper.defineQuantityIn(t).get());
                    dto.setQuantityOut(fieldMapper.defineQuantityOut(t).get());
                    dto.setUomCode(KsssCodeConstants.Uom.TON);
                    dto.setDeparturePointCode(t.getDeparturePoint().getCode());
                    dto.setDestinationPointCode(fieldMapper.defineDestinationPoint(t).get().getCode());
                    dto.setShippingPeriod(t.getShippingPeriod().atEndOfMonth());
                    dto.setDeleted(EntityUtils.resolveDeletedSign(t.isDeleted()));
                    dto.setInnerNominationNumber(t.getRouteTelegramExternalCode());

                    //TODO: check fields - quantityOver

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
