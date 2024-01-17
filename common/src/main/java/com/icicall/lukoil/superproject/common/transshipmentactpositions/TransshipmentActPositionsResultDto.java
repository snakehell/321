package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Data
public class TransshipmentActPositionsResultDto implements Serializable {
    List<TransshipmentActPositionDto> positions;
    String formattedActsLeft;
    String errorMessage;

    private TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions,
                                               String formattedActsLeft) {
        this.positions = positions;
        this.formattedActsLeft = formattedActsLeft;
        this.errorMessage = null;
    }

    public static TransshipmentActPositionsResultDto ofTransshipment(List<TransshipmentActPositionDto> positions,
                                                                     List<TransshipmentActDto> leftActs) {
        return new TransshipmentActPositionsResultDto(positions, getTransshipmentActFormattedData(leftActs));
    }

    public static TransshipmentActPositionsResultDto ofShipment(List<TransshipmentActPositionDto> positions,
                                                                List<ShipmentDto> leftShipments) {
        return new TransshipmentActPositionsResultDto(positions, getShipmentFormattedData(leftShipments));
    }

    public TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions) {
        this.positions = positions;
        this.formattedActsLeft = null;
        this.errorMessage = null;
    }

    public TransshipmentActPositionsResultDto(String errorMessage) {
        this.positions = new ArrayList<>();
        this.formattedActsLeft = null;
        this.errorMessage = errorMessage;
    }

    private static String getTransshipmentActFormattedData(List<TransshipmentActDto> leftActs) {
        if (leftActs == null || leftActs.isEmpty()) {
            return null;
        }

        StringJoiner formattedActs = new StringJoiner(", ");

        leftActs.forEach(a -> formattedActs.add((String.format("№ %s от %s", a.getNumber(),
                a.getDate().toString()))));

        return formattedActs.toString();
    }

    private static String getShipmentFormattedData(List<ShipmentDto> leftShipments) {
        if (leftShipments == null || leftShipments.isEmpty()) {
            return null;
        }

        StringJoiner formattedShipments = new StringJoiner(", ");

        for (ShipmentDto shipment : leftShipments) {
            String formattedShipment = shipment.getVehicleNumber() == null
                    ? String.format("№ %s", shipment.getWaybillNumber())
                    : String.format("%s (№ %s)", shipment.getVehicleNumber(), shipment.getWaybillNumber());

            formattedShipments.add(formattedShipment);
        }

        return formattedShipments.toString();
    }
}
