package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.QualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.web.utils.AmountUtils.findAdditionalAmount;

@Value
public class TransshipmentActValidatorHolder {
    TransshipmentActDto transshipmentAct;
    AmountDto amount;
    BigDecimal grossValue;
    List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams;

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        this.amount = transshipmentAct.getAmount();
        this.grossValue = findAdditionalAmount(transshipmentAct.getAdditionalAmounts(), TON_GROSS)
                .map(AmountDto::getValue)
                .orElse(null);
        this.volumeWeightRecalculationParams = transshipmentAct.getVolumeWeightRecalculationParams();
    }

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct,
                                           BigDecimal volumeTonFromEditor,
                                           UomDto volumeTonUomFromEditor,
                                           BigDecimal grossVolumeTonFromEditor,
                                           String conversionTableNumber,
                                           BigDecimal density15,
                                           BigDecimal density20,
                                           BigDecimal massFractionWater,
                                           BigDecimal massFractionSediments,
                                           BigDecimal massFractionSulfur,
                                           BigDecimal massFractionChlorineSalts,
                                           BigDecimal massFractionChlorineSaltsMg,
                                           BigDecimal actualHumidity,
                                           BigDecimal reducedHumidity) {
        this.transshipmentAct = transshipmentAct;
        this.amount = AmountDto.builder()
                .value(volumeTonFromEditor)
                .uom(volumeTonUomFromEditor)
                .build();
        this.grossValue = grossVolumeTonFromEditor;
        this.volumeWeightRecalculationParams = new ArrayList<>();

        fillVolumeWeightRecalculationParams(conversionTableNumber,
                density15,
                density20,
                massFractionWater,
                massFractionSediments,
                massFractionSulfur,
                massFractionChlorineSalts,
                massFractionChlorineSaltsMg,
                actualHumidity,
                reducedHumidity);
    }

    /**
     * Метод заполняет коллекцию {@code volumeWeightRecalculationParams} данными из веб-интерфейса,
     * вызывать метод только из соответствующего конструктора.
     */
    private void fillVolumeWeightRecalculationParams(String conversionTableNumber,
                                                     BigDecimal density15,
                                                     BigDecimal density20,
                                                     BigDecimal massFractionWater,
                                                     BigDecimal massFractionSediments,
                                                     BigDecimal massFractionSulfur,
                                                     BigDecimal massFractionChlorineSalts,
                                                     BigDecimal massFractionChlorineSaltsMg,
                                                     BigDecimal actualHumidity,
                                                     BigDecimal reducedHumidity) {
        if (StringUtils.hasText(conversionTableNumber)) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                            .qualityIndicator(QualityIndicator.CONVERSION_TABLE_NUMBER)
                            .stringValue(conversionTableNumber)
                            .build());
        }

        if (density15 != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.DENSITY_15)
                    .value(density15)
                    .build());
        }

        if (density20 != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.DENSITY_20)
                    .value(density20)
                    .build());
        }

        if (massFractionWater != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.MASS_FRACTION_WATER)
                    .value(massFractionWater)
                    .build());
        }

        if (massFractionSediments != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.MASS_FRACTION_SEDIMENTS)
                    .value(massFractionSediments)
                    .build());
        }

        if (massFractionSulfur != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.MASS_FRACTION_SULFUR)
                    .value(massFractionSulfur)
                    .build());
        }

        if (massFractionChlorineSalts != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.MASS_FRACTION_CHLORINE_SALTS)
                    .value(massFractionChlorineSalts)
                    .build());
        }

        if (massFractionChlorineSaltsMg != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG)
                    .value(massFractionChlorineSaltsMg)
                    .build());
        }

        if (actualHumidity != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.ACTUAL_HUMIDITY)
                    .value(actualHumidity)
                    .build());
        }

        if (reducedHumidity != null) {
            volumeWeightRecalculationParams.add(VolumeWeightRecalculationParamDto.builder()
                    .qualityIndicator(QualityIndicator.REDUCED_HUMIDITY)
                    .value(reducedHumidity)
                    .build());
        }
    }
}
