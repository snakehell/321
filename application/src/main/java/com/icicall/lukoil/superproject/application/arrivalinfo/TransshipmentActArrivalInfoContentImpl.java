package com.icicall.lukoil.superproject.application.arrivalinfo;

import com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.TRANSSHIPMENT_ACT;

public class TransshipmentActArrivalInfoContentImpl extends AbstractArrivalInfoContent {
    private final TransshipmentAct transshipmentAct;

    public TransshipmentActArrivalInfoContentImpl(TransshipmentAct transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
    }

    @Override
    public TransportEventDatesRelation getTransportEventDatesRelation() {
        return TRANSSHIPMENT_ACT;
    }

    @Override
    public Object getObject() {
        return transshipmentAct;
    }

    @Override
    public LocalDate getArrivalDate() {
        return transshipmentAct.getArrivalDate();
    }

    @Override
    public RouteNode getArrivalPoint() {
        return transshipmentAct.getArrivalPoint();
    }

    @Override
    public LocalDate getBorderCrossingDate() {
        return transshipmentAct.getBorderCrossingDate();
    }

    @Override
    public RouteNode getBorderCrossingPoint() {
        return transshipmentAct.getBorderCrossingPoint();
    }

    @Override
    public LocalDate getForwardingTerminationDate() {
        return transshipmentAct.getForwardingTerminationDate();
    }

    @Override
    public RouteNode getForwardingTerminationPoint() {
        return transshipmentAct.getForwardingTerminationPoint();
    }

    @Override
    public boolean updateArrivalDate(LocalDate arrivalDate) {
        return update(transshipmentAct.getArrivalDate(), arrivalDate, transshipmentAct::setArrivalDate);
    }

    @Override
    public boolean updateArrivalPoint(RouteNode arrivalPoint) {
        return update(transshipmentAct.getArrivalPoint(), arrivalPoint, transshipmentAct::setArrivalPoint);
    }

    @Override
    public boolean updateForwardingTerminationDate(LocalDate terminationDate) {
        return update(transshipmentAct.getForwardingTerminationDate(),
                terminationDate,
                transshipmentAct::setForwardingTerminationDate);
    }

    @Override
    public boolean updateForwardingTerminationPoint(RouteNode forwardingTerminationPoint) {
        return update(transshipmentAct.getForwardingTerminationPoint(),
                forwardingTerminationPoint,
                transshipmentAct::setForwardingTerminationPoint);
    }

    @Override
    public boolean updateBorderCrossingDate(LocalDate borderCrossingDate) {
        return update(transshipmentAct.getBorderCrossingDate(),
                borderCrossingDate,
                transshipmentAct::setBorderCrossingDate);
    }

    @Override
    public boolean updateBorderCrossingPoint(RouteNode borderCrossingPoint) {
        return update(transshipmentAct.getBorderCrossingPoint(),
                borderCrossingPoint,
                transshipmentAct::setBorderCrossingPoint);
    }

    @Override
    public boolean isDeleted() {
        return !CollectionUtils.isEmpty(transshipmentAct.getPositions())
                && transshipmentAct.getPositions()
                        .stream()
                        .allMatch(TransshipmentActPosition::isDeleted);
    }

    @Override
    protected boolean canBeTransportEventDatesExported() {
        return transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && transshipmentAct.getPositions()
                        .stream()
                        .anyMatch(p -> !p.isDeleted());
    }

    @Override
    protected UUID getId() {
        return transshipmentAct.getId();
    }
}
