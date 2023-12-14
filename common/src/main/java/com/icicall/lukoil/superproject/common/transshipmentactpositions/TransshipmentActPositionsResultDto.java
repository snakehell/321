package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Data
public class TransshipmentActPositionsResultDto implements Serializable {
    List<TransshipmentActPositionDto> positions;
    String formattedActsLeft;
    String errorMessage;

    public TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions,
                                              List<TransshipmentActDto> leftActs) {
        this.positions = positions;
        this.formattedActsLeft = getTransshipmentActFormattedData(leftActs);
        this.errorMessage = null;
    }

    public TransshipmentActPositionsResultDto(List<TransshipmentActPositionDto> positions) {
        this.positions = positions;
        this.formattedActsLeft = null;
        this.errorMessage = null;
    }

    public TransshipmentActPositionsResultDto(String errorMessage) {
        this.positions = new ArrayList<>();
        this.formattedActsLeft = null;
        this.errorMessage = errorMessage;
    }

    private String getTransshipmentActFormattedData(List<TransshipmentActDto> leftActs) {
        if (leftActs == null || leftActs.isEmpty()) {
            return null;
        }

        StringJoiner formattedActs = new StringJoiner(", ");

        leftActs.forEach(a -> formattedActs.add((String.format("№ %s от %s", a.getNumber(),
                a.getDate().toString()))));

        return formattedActs.toString();
    }
}
