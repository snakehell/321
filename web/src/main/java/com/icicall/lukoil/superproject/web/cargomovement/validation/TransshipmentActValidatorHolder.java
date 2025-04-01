package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.OilQualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.Value;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Value
public class TransshipmentActValidatorHolder {
    TransshipmentActDto transshipmentAct;
    AmountDto amount;
    List<OilQualityIndicator> oilQualityIndicators;

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        this.amount = transshipmentAct.getAmount();

        this.oilQualityIndicators = transshipmentAct.getVolumeWeightRecalculationParams()
                .stream()
                .map(VolumeWeightRecalculationParamDto::getQualityIndicator)
                .toList();
    }

    public TransshipmentActValidatorHolder(TransshipmentActDto transshipmentAct,
                                           BigDecimal volumeTonFromEditor,
                                           UomDto volumeTonUomFromEditor,
                                           String conversionTableNumber,
                                           BigDecimal density15,
                                           BigDecimal density20,
                                           BigDecimal massFractionWater,
                                           BigDecimal massFractionSediments,
                                           BigDecimal massFractionSulfur,
                                           BigDecimal massFractionChlorineSalts,
                                           BigDecimal massFractionChlorineSaltsMg) {
        this.transshipmentAct = transshipmentAct;
        this.amount = AmountDto.builder()
                .value(volumeTonFromEditor)
                .uom(volumeTonUomFromEditor)
                .build();
        this.oilQualityIndicators = new ArrayList<>();

        fillOilQualityIndicators(conversionTableNumber,
                density15,
                density20,
                massFractionWater,
                massFractionSediments,
                massFractionSulfur,
                massFractionChlorineSalts,
                massFractionChlorineSaltsMg);
    }

    /**
     * Метод заполняет коллекцию {@code oilQualityIndicators} данными из веб-интерфейса, вызывать метод только
     * из соответствующего конструктора.
     */
    private void fillOilQualityIndicators(String conversionTableNumber,
                                          BigDecimal density15,
                                          BigDecimal density20,
                                          BigDecimal massFractionWater,
                                          BigDecimal massFractionSediments,
                                          BigDecimal massFractionSulfur,
                                          BigDecimal massFractionChlorineSalts,
                                          BigDecimal massFractionChlorineSaltsMg) {
        if (StringUtils.hasText(conversionTableNumber)) {
            oilQualityIndicators.add(OilQualityIndicator.CONVERSION_TABLE_NUMBER);
        }

        if (density15 != null) {
            oilQualityIndicators.add(OilQualityIndicator.DENSITY_15);
        }

        if (density20 != null) {
            oilQualityIndicators.add(OilQualityIndicator.DENSITY_20);
        }

        if (massFractionWater != null) {
            oilQualityIndicators.add(OilQualityIndicator.MASS_FRACTION_WATER);
        }

        if (massFractionSediments != null) {
            oilQualityIndicators.add(OilQualityIndicator.MASS_FRACTION_SEDIMENTS);
        }

        if (massFractionSulfur != null) {
            oilQualityIndicators.add(OilQualityIndicator.MASS_FRACTION_SULFUR);
        }

        if (massFractionChlorineSalts != null) {
            oilQualityIndicators.add(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS);
        }

        if (massFractionChlorineSaltsMg != null) {
            oilQualityIndicators.add(OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG);
        }
    }
}
