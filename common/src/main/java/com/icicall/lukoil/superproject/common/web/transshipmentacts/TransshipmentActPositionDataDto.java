package com.icicall.lukoil.superproject.common.web.transshipmentacts;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldNameConstants
public class TransshipmentActPositionDataDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    String producer;
    String vehicleNumber;
    String waybillNumber;
    LocalDate shipmentDate;
    InventoryPositionDataDto inventoryPositionData;
    String documentNumber;
    BigDecimal value;
    BigDecimal deviationOrRemainder;
}
