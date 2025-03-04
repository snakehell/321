package com.icicall.lukoil.superproject.application.shipments;

import com.icicall.lukoil.superproject.common.shipments.TransshipmentActData;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface ShipmentsDeletionDataQuery {
    List<TransshipmentActData> perform(@NonNull UUID shipmentId);
}
