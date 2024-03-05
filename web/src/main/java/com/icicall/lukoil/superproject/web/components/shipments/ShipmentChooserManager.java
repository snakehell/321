package com.icicall.lukoil.superproject.web.components.shipments;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.TankerNamingHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.List;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ShipmentChooserManager {
    private static final String EMPTY = "";

    final ShipmentService service;
    final ShipmentConditionService shipmentConditionService;
    final TankerNamingHelper tankerNamingHelper;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @PostConstruct
    private void init() {
        shipmentConditions = shipmentConditionService.getAll();
        shipmentConditions.sort(Comparator.comparing(ShipmentConditionDto::getName));
    }

    public List<ShipmentDto> search(ShipmentSearchCriteria searchCriteria) {
        return service.getAll(searchCriteria);
    }

    public String getFormatValue(ShipmentDto shipment) {
        if (shipment == null) {
            return EMPTY;
        }

        String vehicleNumber = tankerNamingHelper.getShipmentTankerName(shipment);

        String waybillNumber = StringUtils.hasText(shipment.getWaybillNumber())
                ? " (" + shipment.getWaybillNumber() + ")"
                : EMPTY;

        return vehicleNumber + waybillNumber;
    }
}
