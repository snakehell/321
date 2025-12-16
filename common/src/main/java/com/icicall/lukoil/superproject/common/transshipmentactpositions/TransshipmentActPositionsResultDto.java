package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@Data
public class TransshipmentActPositionsResultDto implements Serializable {
    List<TransshipmentActPositionDto> positions;
    /**
     * Акты, для которых не сформировались позиции.
     */
    List<DocumentInfo> acts;
    /**
     * Отгрузки, для которых не сформировались позиции.
     */
    List<ShipmentDto> shipments;

    public TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions) {
        this.positions = positions;
        acts = Collections.emptyList();
        shipments = Collections.emptyList();
    }

    private TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions,
                                               List<DocumentInfo> acts,
                                               List<ShipmentDto> shipments) {
        this.positions = positions;
        this.acts = acts;
        this.shipments = shipments;
    }

    public static TransshipmentActPositionsResultDto ofTransshipment(List<TransshipmentActPositionDto> positions,
                                                                     List<DocumentInfo> acts) {
        return new TransshipmentActPositionsResultDto(positions, acts, Collections.emptyList());
    }

    public static TransshipmentActPositionsResultDto ofShipment(List<TransshipmentActPositionDto> positions,
                                                                List<ShipmentDto> shipments) {
        return new TransshipmentActPositionsResultDto(positions, Collections.emptyList(), shipments);
    }
}
