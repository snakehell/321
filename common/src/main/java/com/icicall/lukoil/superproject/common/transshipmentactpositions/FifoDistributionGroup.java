package com.icicall.lukoil.superproject.common.transshipmentactpositions;

import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Группа позиций для подбора объема.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FifoDistributionGroup implements Serializable, Comparable<FifoDistributionGroup> {

    /**
     * ГТД / Излишек.
     */
    String name;

    /**
     * Доступно, т.
     */
    BigDecimal availableMass;

    /**
     * Подобрано, т.
     */
    BigDecimal selectedMass;

    /**
     * Позиции к распределению.
     */
    List<TransshipmentActPositionDto> positions;

    /**
     * Группа сформирована на основании излишка.
     */
    boolean basedOnSurplus;

    public FifoDistributionGroup(Map.Entry<Optional<String>, List<TransshipmentActPositionDto>> positionsByCcdGroup) {
        name = positionsByCcdGroup.getKey().orElse(null);
        availableMass = positionsByCcdGroup.getValue()
                .stream()
                .map(TransshipmentActPositionDto::getAmount)
                .map(AmountDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        selectedMass = null;
        positions = positionsByCcdGroup.getValue();
        basedOnSurplus = false;
    }

    public FifoDistributionGroup(TransshipmentActPositionDto positionBySurplus) {
        name = positionBySurplus.getPreviousTransshipmentAct().getNumber();
        availableMass = positionBySurplus.getAmount().getValue();
        selectedMass = null;
        positions = List.of(positionBySurplus);
        basedOnSurplus = true;
    }

    /**
     * Получение сумм подобранного объема позиций в рамках группы.
     */
    public BigDecimal getPositionsSelectedMass() {
        return positions.stream()
                .map(TransshipmentActPositionDto::getSelectedMass)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Получение наиболее приоритетной позиции с минимальной датой, номером, транспортным средством
     * и номером позиции излишка для последующей сортировки при отображении списка групп.
     */
    public TransshipmentActPositionDto getMostPriorityPosition() {
        return positions.stream()
                .min(TransshipmentActPositionComparatorProvider.getPositionComparator())
                .orElseThrow(() -> new IllegalStateException("Priority position is required"));
    }

    @Override
    public int compareTo(@NonNull FifoDistributionGroup other) {
        return TransshipmentActPositionComparatorProvider.getPositionComparator()
                .compare(this.getMostPriorityPosition(), other.getMostPriorityPosition());
    }
}
