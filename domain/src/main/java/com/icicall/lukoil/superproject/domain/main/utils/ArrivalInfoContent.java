package com.icicall.lukoil.superproject.domain.main.utils;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;

import java.time.LocalDate;

public interface ArrivalInfoContent {
    void setArrivalDate(LocalDate arrivalDate);

    void setForwardingTerminationDate(LocalDate terminationDate);

    void setArrivalPoint(RouteNode arrivalPoint);

    void setForwardingTerminationPoint(RouteNode forwardingTerminationPoint);
}
