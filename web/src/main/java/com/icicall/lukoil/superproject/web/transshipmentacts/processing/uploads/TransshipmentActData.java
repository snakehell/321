package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActData {
    @Getter
    TransshipmentActUploadDto dto;
    @Getter
    boolean enabledFifo;
    @Getter
    ShipmentDto shipment;
    @Getter
    List<ShipmentDto> shipments;
    @Getter
    ShipmentConditionDto shipmentCondition;
    @Getter
    UomDto tonUom;
    @Getter
    UomDto uom;
    @Getter
    LocalDate drainActDate;
    String drainActNumber;
    BigDecimal drainActAmount;
    @Getter
    LocalDate drainTillDate;
    @Getter
    ShipmentConditionDto drainShipmentCondition;
    boolean enabledDrainActUpdates;
    boolean enabledFullDrain;

    LocalDate loadingActDate;
    String loadingActNumber;
    BigDecimal loadingActAmount;
    ShipmentConditionDto loadingShipmentCondition;
    RouteNodeDto loadingTransshipmentPoint;
    @Getter
    RouteNodeDto loadingTransshipmentPointToReceipt;
    @Getter
    String loadingDestinationPointCode;
    RouteNodeDto loadingDestinationPoint;
    MaterialTechnicalResourceNodeDto loadingMaterial;
    boolean enabledLoadingActUpdates;
    @Getter
    LocalDate cargoManifestStampDate;
    @Getter
    String tankerName;
    @Getter
    String loadingVehicleNumber;
    @Getter
    LocalDate loadingOrderDate;
    @Getter
    String loadingOrderNumber;
    @Getter
    @Setter
    @NonFinal
    boolean duplicate;

    public EntityField<LocalDate> getActDate(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.drainActDate, drainActDate);
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingActDate, loadingActDate);
        }
        return EntityField.empty();
    }

    public EntityField<String> getActNumber(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.drainActNumber, resolveDrainActNumber());
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingActNumber, loadingActNumber);
        }
        return EntityField.empty();
    }

    public EntityField<RouteNodeDto> getActTransshipmentPoint(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>("transshipmentPoint", extractField(shipment, ShipmentDto::getDestinationStation));
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>("transshipmentPoint", loadingTransshipmentPoint);
        }
        return EntityField.empty();
    }

    public RouteNodeDto getActDestinationPoint(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return extractField(shipment, ShipmentDto::getDestinationStation);
        }
        if (operation == Operation.DISPATCH) {
            return loadingDestinationPoint;
        }
        return null;
    }

    public EntityField<MaterialTechnicalResourceNodeDto> getActMaterial(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.materialCode,
                    extractField(shipment, ShipmentDto::getMaterialTechnicalResource));
        }
        if (operation == Operation.DISPATCH) {
            MaterialTechnicalResourceNodeDto material = loadingMaterial == null
                    ? extractField(shipment, ShipmentDto::getMaterialTechnicalResource)
                    : loadingMaterial;
            return new EntityField<>(Fields.materialCode, material);
        }
        return EntityField.empty();
    }

    public EntityField<ShipmentConditionDto> getActShipmentCondition(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.drainShipmentConditionCode, drainShipmentCondition);
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingShipmentConditionCode, loadingShipmentCondition);
        }
        return EntityField.empty();
    }

    public EntityField<BigDecimal> getActPositionAmount(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.drainAmount, resolveDrainAmount());
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingAmount, loadingActAmount);
        }
        return EntityField.empty();
    }

    public UomDto getUom(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return drainActAmount == null && enabledFullDrain
                    ? tonUom
                    : uom;
        }
        if (operation == Operation.DISPATCH) {
            return uom;
        }
        throw new IllegalStateException("Unknown upload act operation: " + operation);
    }

    public boolean isEnabledUpdates(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return enabledDrainActUpdates;
        }
        if (operation == Operation.DISPATCH) {
            return enabledLoadingActUpdates;
        }
        throw new IllegalStateException("Unknown upload act operation: " + operation);
    }

    public String getCustomsCargoDeclaration() {
        return Optional.ofNullable(dto.getCustomsCargoDeclaration())
                .map(String::strip)
                .filter(StringUtils::hasText)
                .orElse(null);
    }

    private String resolveDrainActNumber() {
        if (!StringUtils.hasText(drainActNumber) && enabledFullDrain) {
            return Objects.requireNonNullElse(shipments, List.<ShipmentDto>of())
                    .stream()
                    .map(ShipmentDto::getWaybillNumber)
                    .filter(StringUtils::hasText)
                    .map(String::strip)
                    .findFirst()
                    .orElse(null);
        }
        return drainActNumber;
    }

    private BigDecimal resolveDrainAmount() {
        if (drainActAmount == null && enabledFullDrain) {
            return Objects.requireNonNullElse(shipments, List.<ShipmentDto>of())
                    .stream()
                    .map(ShipmentDto::getWeight)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal::add)
                    .orElse(null);
        }
        return drainActAmount;
    }

    @Value
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class EntityField<T> {
        String fieldName;
        T value;

        private static <T> EntityField<T> empty() {
            return new EntityField<>("", null);
        }

        public boolean isEmpty() {
            return value == null;
        }
    }
}
