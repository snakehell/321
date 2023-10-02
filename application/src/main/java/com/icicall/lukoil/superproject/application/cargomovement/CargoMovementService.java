package com.icicall.lukoil.superproject.application.cargomovement;

import com.icicall.lukoil.superproject.application.shipments.ShipmentActsReportQuery;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsReportQuery;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoMovementService {
    TransshipmentActsReportQuery transshipmentActsReportQuery;
    ShipmentActsReportQuery shipmentActsReportQuery;
    ShipmentService shipmentService;
    TransshipmentActService transshipmentActService;
    UomService uomService;

    public List<CargoMovementReportDto> getReports(@NotNull CargoMovementSearchCriteria cargoMovementSearchCriteria) {
        if (cargoMovementSearchCriteria.getReportDataType() == ReportDataType.SHIPMENT) {
            return shipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        if (cargoMovementSearchCriteria.getReportDataType() == ReportDataType.TRANSSHIPMENT) {
            return transshipmentActsReportQuery.perform(cargoMovementSearchCriteria);
        }
        return Collections.emptyList();
    }

    public List<TransshipmentActPositionDto> buildPositions(@NotEmpty List<CargoMovementReportDto> dtos) {
        ReportDataType dataType = dtos.get(0).getDataType();
        Collection<UUID> ids = dtos.stream()
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());
        if (dataType == ReportDataType.SHIPMENT) {
            return buildActPositionsFromShipments(ids);
        }
        if (dataType == ReportDataType.TRANSSHIPMENT) {
            return buildActPositionsFromActs(ids);
        }
        return Collections.emptyList();
    }

    private List<TransshipmentActPositionDto> buildActPositionsFromShipments(Collection<UUID> ids) {
        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);
        ShipmentSearchCriteria searchCriteria = ShipmentSearchCriteria.builder()
                .ids(ids)
                .build();

        return shipmentService.getAll(searchCriteria)
                .stream()
                .map(shipment -> TransshipmentActPositionDto.builder()
                        .id(UUID.randomUUID())
                        .shipment(shipment)
                        .amount(AmountDto.builder()
                                .uom(uom)
                                .value(shipment.getWeight())
                                .build())
                        .build())
                .collect(Collectors.toList());
    }

    private List<TransshipmentActPositionDto> buildActPositionsFromActs(Collection<UUID> ids) {
        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(ids)
                .build();

        return transshipmentActService.getActs(searchCriteria)
                .stream()
                .flatMap(act -> act.getPositions().stream()
                        .filter(position -> !position.isDeleted())
                        .map(position -> TransshipmentActPositionDto.builder()
                                .id(UUID.randomUUID())
                                .previousTransshipmentAct(act)
                                .shipment(position.getShipment())
                                .planBatch(position.getPlanBatch())
                                .salesOrder(position.getSalesOrder())
                                .salesOrderPosition(position.getSalesOrderPosition())
                                .amount(copy(position.getAmount()))
                                .additionalAmounts(position.getAdditionalAmounts()
                                        .stream()
                                        .map(this::copy)
                                        .collect(Collectors.toCollection(ArrayList::new)))
                                .build()))
                .collect(Collectors.toList());
    }

    private AmountDto copy(AmountDto source) {
        return AmountDto.builder()
                .value(source.getValue())
                .uom(source.getUom())
                .build();
    }
}
