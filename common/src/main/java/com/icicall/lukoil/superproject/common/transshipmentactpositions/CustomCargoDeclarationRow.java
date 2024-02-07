package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CustomCargoDeclarationRow implements Serializable {
    String customsCargoDeclaration;
    BigDecimal availableMass;
    BigDecimal selectedMass;
    List<TransshipmentActPositionDto> positions;

    public CustomCargoDeclarationRow(
            Map.Entry<Optional<String>, List<TransshipmentActPositionDto>> positionsByCcdGroup) {

        customsCargoDeclaration = positionsByCcdGroup.getKey().orElse(null);
        availableMass = positionsByCcdGroup.getValue().stream()
                .map(TransshipmentActPositionDto::getAmount)
                .map(AmountDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        selectedMass = null;
        positions = positionsByCcdGroup.getValue();
    }
}
