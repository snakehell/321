package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.application.shipments.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsReportQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementService {
    TransshipmentActsReportQuery transshipmentActsReportQuery;
    ShipmentActsReportQuery shipmentActsReportQuery;

    public List<CargoMovementReportDto> getReports(@NotNull CargoMovementSearchCriteria cargoMovementSearchCriteria) {
        if (cargoMovementSearchCriteria.getReportDataType() == ReportDataType.SHIPMENT) {
            return shipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        if (cargoMovementSearchCriteria.getReportDataType() == ReportDataType.TRANSSHIPMENT) {
            return transshipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        return Collections.emptyList();
    }

    public TransshipmentActDto copy(UUID id) {
        return TransshipmentActDto.builder()
                .id(UUID.randomUUID())
                .operation(Operation.RECEIPT)
                .build();
    }

    public TransshipmentActDto get(UUID id) {
        return TransshipmentActDto.builder()
                .id(UUID.randomUUID())
                .operation(Operation.RECEIPT)
                .cargoType(CargoType.OIL)
                .build();
    }
}
