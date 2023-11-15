package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static java.lang.String.format;

public class TransshipmentActPositionValidationStrategy
        implements EntityValidationStrategy<TransshipmentActPosition> {

    @Override
    public void validate(TransshipmentActPosition entity, ExportResult.Builder exportResult) {
        if (entity.getTransshipmentAct().getCargoType() == CargoType.OIL_PRODUCT
                && entity.getShipment() != null
                && entity.getPreviousTransshipmentAct() == null) {
            ShipmentCondition shipmentCondition = entity.getShipment().getShipmentCondition();
            boolean waterTransportation = shipmentCondition != null
                    && (SEA.equals(shipmentCondition.getCode()) || RIVER.equals(shipmentCondition.getCode()));

            if (waterTransportation && entity.getShipment().getTanker() == null) {
                exportResult.addError(format("Для отгрузки %s не указан танкер", entity.getShipment().getCode()));
            }
        }
    }
}
