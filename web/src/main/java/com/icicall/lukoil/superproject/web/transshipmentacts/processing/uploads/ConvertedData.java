package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class ConvertedData {
    /**
     * Строка файла.
     */
    @Getter
    TransshipmentActUploadDto dto;
    /**
     * Признак подбора отгрузок по ФИФО (настройка конфигурации загрузки).
     */
    @Getter
    boolean enabledFifo;
    /**
     * Признак слива заводской отгрузки в полном объеме.
     */
    @Getter
    boolean enabledFullDrain;
    /**
     * Признак разрешения на изменение актов слива.
     */
    @Getter
    boolean enabledDrainActUpdates;
    /**
     * Признак разрешения на изменение актов отгрузки.
     */
    @Getter
    boolean enabledLoadingActUpdates;
    /**
     * Признак активности проверки пункта назначения актов отгрузки.
     */
    @Getter
    boolean enabledDestinationPointCheck;
    /**
     * Узел операции по умолчанию (настройка конфигурации загрузки).
     */
    @Getter
    RouteNodeDto loadingTransshipmentPointToReceipt;
    /**
     * Единица измерения Тонна (единица измерения по умолчанию для хранения актов).
     */
    @Getter
    UomDto tonUom;
    /**
     * Условие отгрузки.
     */
    @Getter
    ShipmentConditionDto shipmentCondition;
    /**
     * Единица измерения объемов в файле.
     */
    @Getter
    UomDto uom;
    /**
     * Дата акта слива.
     */
    @Getter
    LocalDate drainActDate;
    /**
     * Объем позиции акта слива.
     */
    @Getter
    BigDecimal drainActAmount;
    /**
     * Верхний предел даты слива для поиска существующего акта.
     */
    @Getter
    LocalDate drainTillDate;
    /**
     * Условие отгрузки акта слива.
     */
    @Getter
    ShipmentConditionDto drainShipmentCondition;
    /**
     * Дата акта отгрузки.
     */
    @Getter
    LocalDate loadingActDate;
    /**
     * Номер акта отгрузки.
     */
    @Getter
    String loadingActNumber;
    /**
     * Объем позиции акта отгрузки.
     */
    @Getter
    BigDecimal loadingActAmount;
    /**
     * Условие отгрузки акта отгрузки.
     */
    @Getter
    ShipmentConditionDto loadingShipmentCondition;
    @Getter
    String loadingDestinationPointCode;
    @Getter
    RouteNodeDto loadingDestinationPoint;
    @Getter
    MaterialTechnicalResourceNodeDto loadingMaterial;
    /**
     * Наименование танкера для актов отгрузки.
     */
    String tankerName;
    /**
     * Cargo manifest stamp date (дата штампа, для актов отгрузки).
     */
    @Getter
    LocalDate cargoManifestStampDate;
    /**
     * Loading order date (дата поручения на погрузку, для актов отгрузки).
     */
    @Getter
    LocalDate loadingOrderDate;

    boolean isShipmentDocumentRestricted() {
        return StringUtils.hasText(dto.getWaybillNumber());
    }

    UUID getDtoId() {
        return dto.getId();
    }

    /**
     * Номер акта слива.
     */
    String getDrainActNumber() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getDrainActNumber());
    }

    /**
     * Номер грузовой таможенной декларации (для факт.отгрузки).
     */
    String getCustomsCargoDeclaration() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getCustomsCargoDeclaration());
    }

    String getWaybillNumber() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getWaybillNumber());
    }

    String getVehicleNumber() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getVehicleNumber());
    }

    String getShipmentDate() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getShipmentDate());
    }

    Integer getLineNumber() {
        return dto.getLineNumber();
    }

    BigDecimal getLoadingAmountTotal() {
        return Optional.ofNullable(dto.getLoadingAmountTotal())
                .map(ConversionUtils::convertToExistBigDecimal)
                .orElse(null);
    }

    /**
     * Номер ТС погрузки.
     */
    String getLoadingVehicleNumber() {
        if (StringUtils.hasText(tankerName)) {
            return tankerName;
        }
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getLoadingVehicleNumber());
    }

    String getLoadingContainerNumber() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getLoadingContainerNumber());
    }

    /**
     * Loading order number (номер поручения на погрузку, для актов отгрузки).
     */
    String getLoadingOrderNumber() {
        return com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip(dto.getLoadingInstruction());
    }

    BigDecimal getConversionRate() {
        return UomUtils.getConversionRate(uom.getCode(), tonUom.getCode());
    }
}
