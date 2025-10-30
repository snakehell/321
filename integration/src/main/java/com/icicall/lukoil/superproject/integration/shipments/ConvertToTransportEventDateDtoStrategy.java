package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class ConvertToTransportEventDateDtoStrategy implements ConvertEntityToRequestDtoStrategy<
        Collection<TransportEventDatesInfoContent>, Collection<TransportEventDateDto>> {

    @Override
    public Collection<TransportEventDateDto> convert(Collection<TransportEventDatesInfoContent> entities,
                                                     ExportResult.Builder exportResult) {

        return entities.stream()
                .map(entity -> {
                    TransportEventDateDto transportEventDate = new TransportEventDateDto();
                    transportEventDate.setTransportType(entity.getShipmentCondition().getCode());
                    transportEventDate.setActNumber(entity.getActNumber());
                    transportEventDate.setActDate(entity.getActDate());
                    transportEventDate.setActId(entity.getActId());
                    transportEventDate.setVehicleNumber(entity.getVehicleNumber());

                    Optional.ofNullable(entity.getTanker())
                            .flatMap(t -> TankerNameByDateMatcher.findByDate(t.getTankerNames(),
                                    TankerName::getSinceDate,
                                    TankerName::getTillDate,
                                    entity.getActDate()))
                            .map(TankerName::getId)
                            .map(UUID::toString)
                            .ifPresent(transportEventDate::setVehicleNameId);

                    transportEventDate.setInitialShipmentId(entity.getInitialShipmentId());

                    String ticketCode = entity.getTicketCode();
                    if (StringUtils.isBlank(ticketCode)) {
                        transportEventDate.setMsId(entity.getCode());
                    } else {
                        transportEventDate.setCode(entity.getCode());
                    }
                    transportEventDate.setTicketCode(ticketCode);
                    transportEventDate.setArrival(entity.getArrivalDate());
                    transportEventDate.setArrivalLocation(extractField(entity.getArrivalPoint(), RouteNode::getCode));
                    transportEventDate.setBorderCrossing(entity.getBorderCrossingDate());
                    transportEventDate.setBorderCrossingLocation(
                            extractField(entity.getBorderCrossingPoint(), RouteNode::getCode));
                    transportEventDate.setExpDate(entity.getForwardingTerminationDate());
                    transportEventDate.setExpEndLocation(
                            extractField(entity.getForwardingTerminationPoint(), RouteNode::getCode));

                    return transportEventDate;
                })
                .toList();
    }
}
