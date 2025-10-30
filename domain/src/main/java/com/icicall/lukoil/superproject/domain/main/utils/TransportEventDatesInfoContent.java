package com.icicall.lukoil.superproject.domain.main.utils;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;

import java.time.LocalDate;
import java.util.UUID;

public interface TransportEventDatesInfoContent {
    ShipmentCondition getShipmentCondition();

    String getActNumber();

    LocalDate getActDate();

    String getVehicleNumber();

    String getInitialShipmentId();

    String getActId();

    String getCode();

    String getTicketCode();

    LocalDate getArrivalDate();

    LocalDate getForwardingTerminationDate();

    RouteNode getArrivalPoint();

    RouteNode getForwardingTerminationPoint();

    Tanker getTanker();

    UUID getId();

    LocalDate getBorderCrossingDate();

    RouteNode getBorderCrossingPoint();
}
