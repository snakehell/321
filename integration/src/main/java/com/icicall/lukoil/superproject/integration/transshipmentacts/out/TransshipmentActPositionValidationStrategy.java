package com.icicall.lukoil.superproject.integration.transshipmentacts.out;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.RIVER;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static java.text.MessageFormat.format;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPositionValidationStrategy
        implements EntityValidationStrategy<TransshipmentActPosition> {
    ResourceBundle messagesBundle;

    @Override
    public void validate(TransshipmentActPosition entity, ExportResult.Builder exportResult) {
        if (entity.getTransshipmentAct().getCargoType() == CargoType.OIL_PRODUCT
                && entity.getShipment() != null
                && entity.getPreviousTransshipmentAct() == null) {
            ShipmentCondition shipmentCondition = entity.getShipment().getShipmentCondition();
            boolean waterTransportation = shipmentCondition != null
                    && (SEA.equals(shipmentCondition.getCode()) || RIVER.equals(shipmentCondition.getCode()));

            if (waterTransportation && entity.getShipment().getTanker() == null) {
                exportResult.addError(format(messagesBundle.getString("unknownShipmentTanker"),
                        entity.getShipment().getCode()));
            }
        }

        if (entity.getTransshipmentAct().getCargoType() == CargoType.OIL_PRODUCT
                && entity.getPreviousTransshipmentAct() == null
                && entity.getInventoryPositionSurplus() != null) {

            if (!StringUtils.hasText(entity.getInventoryPositionSurplus().getExternalCode())) {
                exportResult.addError(format(messagesBundle.getString("unknownInventoryPositionExternalCode"),
                        entity.getInventoryPositionSurplus().getInventory().getNumber(),
                        entity.getInventoryPositionSurplus().getNumber()));
            }
        }
    }
}
