package com.icicall.lukoil.superproject.domain.main.utils;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.time.LocalDate;

/**
 * Интерфейс, дающий доступ к установлению значений полей транспортных событий.
 * Используется при обработке и сохранении ArrivalInfoDto, получаемых из УЦП.
 */
public interface ArrivalInfoContent {
    void setArrivalDate(LocalDate arrivalDate);

    void setForwardingTerminationDate(LocalDate terminationDate);

    void setArrivalPoint(RouteNode arrivalPoint);

    void setForwardingTerminationPoint(RouteNode forwardingTerminationPoint);

    void setBorderCrossingDate(LocalDate borderCrossingDate);

    void setBorderCrossingPoint(RouteNode borderCrossingPoint);
}
