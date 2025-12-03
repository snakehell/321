package com.icicall.lukoil.superproject.common.web.shipments;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transportevents.TransportEventsInfo;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ShipmentDto implements Serializable, Identifiable<UUID>, TransportEventsInfo {
    UUID id;
    String code;
    SalesMarket salesMarket;
    String shipmentOrder;
    String shipmentRequest;
    String shipmentOrderPosition;
    String shipmentRequestPosition;
    LocalDate shipmentDate;
    LocalDate shippingDate;
    String ccd;
    MaterialTechnicalResourceNodeDto materialTechnicalResource;
    BigDecimal weight;
    BigDecimal weightWithImpurities;
    BigDecimal netWeight;
    BigDecimal quantity;
    String waybillNumber;
    String vehicleNumber;
    String moveCategory;
    ShipmentConditionDto shipmentCondition;
    RouteNodeDto departureStation;
    RouteNodeDto destinationStation;
    RouteNodeDto borderCrossingStation;
    CounterpartyDto refinery;
    CounterpartyDto shipper;
    CounterpartyDto consignee;
    CounterpartyDto forwarder;
    CounterpartyDto resourceOwner;
    boolean confirmed;
    CounterpartyDto payer;
    String certificateOfQuality;
    String ticketCode;
    String routeTelegramNumber;
    TankerDto tanker;
    boolean deleted;
    String contractNumber;
    String orderNumberLukoil;
    String orderPositionLukoil;
    String systemSender;
    RouteNodeDto arrivalPoint;
    LocalDate arrivalDate;
    RouteNodeDto forwardingTerminationPoint;
    LocalDate forwardingTerminationDate;
    RouteNodeDto borderCrossingPoint;
    LocalDate borderCrossingDate;
}
