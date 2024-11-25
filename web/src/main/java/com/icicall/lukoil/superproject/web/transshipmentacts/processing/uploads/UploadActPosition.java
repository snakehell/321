package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Pair;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.joining;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode
class UploadActPosition {
    @Getter(AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    List<ConvertedData> sources;
    @EqualsAndHashCode.Exclude
    UomDto tonUom;
    @EqualsAndHashCode.Exclude
    UomDto uom;
    @EqualsAndHashCode.Exclude
    String shipmentDate;
    @EqualsAndHashCode.Exclude
    ShipmentConditionDto drainShipmentCondition;
    @Getter
    @Setter
    @EqualsAndHashCode.Exclude
    List<ShipmentDto> shipments;
    MaterialTechnicalResourceNodeDto loadingMaterial;
    String waybillNumber;
    String vehicleNumber;
    ShipmentConditionDto shipmentCondition;
    String customsCargoDeclaration;
    String containerNumber;
    BigDecimal amount;
    LocalDate drainTillDate;
    LocalDate drainActDate;
    LocalDate shipmentDateTill;
    UUID previousActId;
    boolean enabledDrainActUpdates;
    boolean enabledLoadingActUpdates;
    boolean enabledFullDrain;

    UploadActPosition(ConvertedData convertedData, UploadAct uploadAct) {
        waybillNumber = convertedData.getWaybillNumber();
        vehicleNumber = convertedData.getVehicleNumber();
        shipmentCondition = convertedData.getShipmentCondition();
        drainShipmentCondition = convertedData.getDrainShipmentCondition();
        enabledDrainActUpdates = convertedData.isEnabledDrainActUpdates();
        enabledLoadingActUpdates = convertedData.isEnabledLoadingActUpdates();
        enabledFullDrain = convertedData.isEnabledFullDrain();

        drainTillDate = convertedData.getDrainTillDate();
        drainActDate = convertedData.getDrainActDate();
        shipmentDateTill = drainTillDate == null
                ? drainActDate
                : drainTillDate;

        Operation operation = uploadAct.getOperation();
        if (operation == Operation.RECEIPT) {
            amount = convertedData.getDrainActAmount();
            uom = amount == null && enabledFullDrain
                    ? convertedData.getTonUom()
                    : convertedData.getUom();
        } else if (operation == Operation.DISPATCH) {
            containerNumber = convertedData.getLoadingContainerNumber();
            amount = convertedData.getLoadingActAmount();
            uom = convertedData.getUom();
            loadingMaterial = convertedData.getLoadingMaterial();
        }

        customsCargoDeclaration = convertedData.getCustomsCargoDeclaration();
        shipmentDate = convertedData.getShipmentDate();
        tonUom = convertedData.getTonUom();
        previousActId = uploadAct.findPreviousAct(convertedData.getDtoId())
                .map(TransshipmentActDto::getId)
                .orElse(null);
        sources = new ArrayList<>();
    }

    void add(ConvertedData convertedData) {
        sources.add(convertedData);
    }

    boolean isShipmentDocumentRestricted() {
        return StringUtils.hasText(waybillNumber);
    }

    String getLineNumbers() {
        return sources.stream()
                .map(ConvertedData::getLineNumber)
                .map(Objects::toString)
                .collect(joining(", "));
    }

    Set<LocalDate> getCargoManifestStampDates() {
        return sources.stream()
                .map(ConvertedData::getCargoManifestStampDate)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    Set<Pair<String, LocalDate>> getLoadingOrders() {
        return sources.stream()
                .filter(p -> p.getLoadingOrderDate() != null && StringUtils.hasText(p.getLoadingOrderNumber()))
                .map(p -> Pair.of(p.getLoadingOrderNumber(), p.getLoadingOrderDate()))
                .collect(Collectors.toSet());
    }

    //TODO: check if multiple stages
    Optional<BigDecimal> findNextStageAmount() {
        return sources.stream()
                .map(ConvertedData::getLoadingActAmount)
                .reduce(BigDecimal::add);
    }

    BigDecimal getConversionRate() {
        return UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
    }
}
