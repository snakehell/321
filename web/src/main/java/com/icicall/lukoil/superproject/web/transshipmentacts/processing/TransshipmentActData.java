package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto.Fields;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.NonFinal;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Builder
public class TransshipmentActData {
    @Getter
    TransshipmentActUploadDto dto;
    @Getter
    boolean enabledFifo;
    @Getter
    Shipment shipment;
    @Getter
    List<Shipment> shipments;
    @Getter
    ShipmentCondition shipmentCondition;
    @Getter
    Uom tonUom;
    @Getter
    Uom uom;
    @Getter
    LocalDate drainActDate;
    String drainActNumber;
    BigDecimal drainActAmount;
    @Getter
    ShipmentCondition drainShipmentCondition;

    LocalDate loadingActDate;
    String loadingActNumber;
    BigDecimal loadingActAmount;
    ShipmentCondition loadingShipmentCondition;
    RouteNode loadingTransshipmentPoint;
    @Getter
    RouteNode loadingTransshipmentPointToReceipt;
    @Getter
    String loadingDestinationPointCode;
    RouteNode loadingDestinationPoint;
    MaterialTechnicalResource loadingMaterial;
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
            return new EntityField<>(Fields.drainActNumber, drainActNumber);
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingActNumber, loadingActNumber);
        }
        return EntityField.empty();
    }

    public EntityField<RouteNode> getActTransshipmentPoint(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>("transshipmentPoint", extractField(shipment, Shipment::getDestinationStation));
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>("transshipmentPoint", loadingTransshipmentPoint);
        }
        return EntityField.empty();
    }

    public RouteNode getActDestinationPoint(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return extractField(shipment, Shipment::getDestinationStation);
        }
        if (operation == Operation.DISPATCH) {
            return loadingDestinationPoint;
        }
        return null;
    }

    public EntityField<MaterialTechnicalResource> getActMaterial(Operation operation) {
        if (operation == Operation.RECEIPT) {
            return new EntityField<>(Fields.materialCode,
                    extractField(shipment, Shipment::getMaterialTechnicalResource));
        }
        if (operation == Operation.DISPATCH) {
            MaterialTechnicalResource material = loadingMaterial == null
                    ? extractField(shipment, Shipment::getMaterialTechnicalResource)
                    : loadingMaterial;
            return new EntityField<>(Fields.materialCode, material);
        }
        return EntityField.empty();
    }

    public EntityField<ShipmentCondition> getActShipmentCondition(Operation operation) {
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
            return new EntityField<>(Fields.drainAmount, drainActAmount);
        }
        if (operation == Operation.DISPATCH) {
            return new EntityField<>(Fields.loadingAmount, loadingActAmount);
        }
        return EntityField.empty();
    }

    public String getCustomsCargoDeclaration() {
        return Optional.ofNullable(dto.getCustomsCargoDeclaration())
                .map(String::strip)
                .filter(StringUtils::hasText)
                .orElse(null);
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
