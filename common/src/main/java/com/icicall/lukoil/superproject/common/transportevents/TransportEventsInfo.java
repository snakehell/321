package com.icicall.lukoil.superproject.common.transportevents;

import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;

import java.time.LocalDate;

/**
 * Интерфейс для определения обязательности полей транспортных событий.
 * Используется при ручном вводе данных в редакторах.
 */
public interface TransportEventsInfo {
    LocalDate getArrivalDate();

    RouteNodeDto getArrivalPoint();

    LocalDate getBorderCrossingDate();

    RouteNodeDto getBorderCrossingPoint();

    LocalDate getForwardingTerminationDate();

    RouteNodeDto getForwardingTerminationPoint();

    default boolean isArrivalDateRequired() {
        return getArrivalPoint() != null
                || isAnyNonArrivalFieldFilled();
    }

    default boolean isArrivalPointRequired() {
        return getArrivalDate() != null
                || isAnyNonArrivalFieldFilled();
    }

    default boolean isBorderCrossingPointRequired() {
        return getBorderCrossingDate() != null;
    }

    default boolean isForwardingTerminationPointRequired() {
        return getForwardingTerminationDate() != null;
    }

    private boolean isAnyNonArrivalFieldFilled() {
        return getBorderCrossingDate() != null
                || getBorderCrossingPoint() != null
                || getForwardingTerminationDate() != null
                || getForwardingTerminationPoint() != null;
    }
}
