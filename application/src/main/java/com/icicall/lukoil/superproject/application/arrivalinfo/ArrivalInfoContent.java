package com.icicall.lukoil.superproject.application.arrivalinfo;

import com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Интерфейс, дающий доступ к установлению значений полей транспортных событий.
 * Используется при обработке и сохранении ArrivalInfoDto, получаемых из УЦП.
 */
public interface ArrivalInfoContent {

    TransportEventDatesRelation getTransportEventDatesRelation();

    Object getObject();

    LocalDate getArrivalDate();

    RouteNode getArrivalPoint();

    LocalDate getBorderCrossingDate();

    RouteNode getBorderCrossingPoint();

    LocalDate getForwardingTerminationDate();

    RouteNode getForwardingTerminationPoint();

    boolean updateArrivalDate(LocalDate arrivalDate);

    boolean updateArrivalPoint(RouteNode arrivalPoint);

    boolean updateForwardingTerminationDate(LocalDate terminationDate);

    boolean updateForwardingTerminationPoint(RouteNode forwardingTerminationPoint);

    boolean updateBorderCrossingDate(LocalDate borderCrossingDate);

    boolean updateBorderCrossingPoint(RouteNode borderCrossingPoint);

    boolean isDeleted();

    void requestTransportEventDatesExport();

    UUID getExportEntityId();
}
