package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.NonNull;

import java.util.Optional;

public interface MultipleTransportationOrderWithPreviousChangeNumberFindQuery {
    Optional<TransportationOrderDto> perform(@NonNull Integer outgoingNumber);
}
