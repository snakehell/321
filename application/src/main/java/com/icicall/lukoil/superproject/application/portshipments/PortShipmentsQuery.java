package com.icicall.lukoil.superproject.application.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface PortShipmentsQuery {
    List<PortShipmentDto> perform(@NonNull PortShipmentSearchCriteria searchCriteria);
}
