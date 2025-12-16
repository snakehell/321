package com.icicall.lukoil.superproject.application.arrivalinfo;

import com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.SHIPMENT;

public class ShipmentArrivalInfoContentImpl extends AbstractArrivalInfoContent {
    private final Shipment shipment;

    public ShipmentArrivalInfoContentImpl(Shipment shipment) {
        this.shipment = shipment;
    }

    @Override
    public TransportEventDatesRelation getTransportEventDatesRelation() {
        return SHIPMENT;
    }

    @Override
    public Object getObject() {
        return shipment;
    }

    @Override
    public LocalDate getArrivalDate() {
        return shipment.getArrivalDate();
    }

    @Override
    public RouteNode getArrivalPoint() {
        return shipment.getArrivalPoint();
    }

    @Override
    public LocalDate getBorderCrossingDate() {
        return shipment.getBorderCrossingDate();
    }

    @Override
    public RouteNode getBorderCrossingPoint() {
        return shipment.getBorderCrossingPoint();
    }

    @Override
    public LocalDate getForwardingTerminationDate() {
        return shipment.getForwardingTerminationDate();
    }

    @Override
    public RouteNode getForwardingTerminationPoint() {
        return shipment.getForwardingTerminationPoint();
    }

    @Override
    public boolean updateArrivalDate(LocalDate arrivalDate) {
        return update(shipment.getArrivalDate(), arrivalDate, shipment::setArrivalDate);
    }

    @Override
    public boolean updateArrivalPoint(RouteNode arrivalPoint) {
        return update(shipment.getArrivalPoint(), arrivalPoint, shipment::setArrivalPoint);
    }

    @Override
    public boolean updateForwardingTerminationDate(LocalDate terminationDate) {
        return update(shipment.getForwardingTerminationDate(), terminationDate, shipment::setForwardingTerminationDate);
    }

    @Override
    public boolean updateForwardingTerminationPoint(RouteNode forwardingTerminationPoint) {
        return update(shipment.getForwardingTerminationPoint(),
                forwardingTerminationPoint,
                shipment::setForwardingTerminationPoint);
    }

    @Override
    public boolean updateBorderCrossingDate(LocalDate borderCrossingDate) {
        return update(shipment.getBorderCrossingDate(), borderCrossingDate, shipment::setBorderCrossingDate);
    }

    @Override
    public boolean updateBorderCrossingPoint(RouteNode borderCrossingPoint) {
        return update(shipment.getBorderCrossingPoint(), borderCrossingPoint, shipment::setBorderCrossingPoint);
    }

    @Override
    public boolean isDeleted() {
        return shipment.isDeleted();
    }

    @Override
    protected boolean canBeTransportEventDatesExported() {
        return !shipment.isDeleted();
    }

    @Override
    protected UUID getId() {
        return shipment.getId();
    }
}
