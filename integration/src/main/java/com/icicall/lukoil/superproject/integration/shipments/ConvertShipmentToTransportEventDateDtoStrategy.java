package com.icicall.lukoil.superproject.integration.shipments;

import com.icicall.lukoil.superproject.common.tankers.TankerNameByDateMatcher;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerName;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

public class ConvertShipmentToTransportEventDateDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<Shipment>, Collection<TransportEventDateDto>> {

    @Override
    public Collection<TransportEventDateDto> convert(Collection<Shipment> shipments,
                                                     ExportResult.Builder exportResult) {

        return shipments.stream()
                .map(shipment -> {
                    TransportEventDateDto transportEventDate = new TransportEventDateDto();
                    transportEventDate.setTransportType(shipment.getShipmentCondition().getCode());
                    transportEventDate.setActNumber(shipment.getWaybillNumber());
                    transportEventDate.setActDate(shipment.getShipmentDate());
                    transportEventDate.setVehicleNumber(shipment.getVehicleNumber());

                    Optional.ofNullable(shipment.getTanker())
                            .flatMap(t -> TankerNameByDateMatcher.findByDate(t.getTankerNames(),
                                    TankerName::getSinceDate,
                                    TankerName::getTillDate,
                                    shipment.getShipmentDate()))
                            .map(TankerName::getId)
                            .map(UUID::toString)
                            .ifPresent(transportEventDate::setVehicleNameId);

                    transportEventDate.setInitialShipmentId(shipment.getId().toString());

                    String ticketCode = shipment.getTicketCode();
                    if (StringUtils.isBlank(ticketCode)) {
                        transportEventDate.setMsId(shipment.getCode());
                    } else {
                        transportEventDate.setCode(shipment.getCode());
                    }
                    transportEventDate.setTicketCode(ticketCode);
                    transportEventDate.setArrival(shipment.getArrivalDate());
                    transportEventDate.setBorderCrossing(shipment.getForwardingTerminationDate());
                    transportEventDate.setArrivalLocation(extractField(shipment.getArrivalPoint(), RouteNode::getCode));
                    transportEventDate.setBorderCrossingLocation(
                            extractField(shipment.getForwardingTerminationPoint(), RouteNode::getCode));

                    return transportEventDate;
                })
                .toList();
    }
}
