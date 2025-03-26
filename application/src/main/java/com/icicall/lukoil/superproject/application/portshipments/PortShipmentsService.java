package com.icicall.lukoil.superproject.application.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentDto;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PortShipmentsService {

    PortShipmentsQuery portShipmentsQuery;

    public List<PortShipmentDto> getAll(@NonNull PortShipmentSearchCriteria searchCriteria) {
        return portShipmentsQuery.perform(searchCriteria);
    }
}
