package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActsDistributionInfo {
    boolean selected;
    boolean disabled;
    String routeTelegramNumber;
    BigDecimal lossCoefficient;
    String producerName;
    BigDecimal headMass;
    BigDecimal tailMass;
    BigDecimal distributedHeadValue;
    BigDecimal distributedTailValue;
    BigDecimal unavailableHeadValue;
    BigDecimal availableHeadValue;
    BigDecimal availableTailValue;
    List<AvailableDistribution> distributedHead;
    List<AvailableDistribution> distributedTail;
    List<AvailableDistribution> unavailableHead;
    List<AvailableDistribution> availableHead;
    List<AvailableDistribution> availableTail;

    public ActsDistributionInfo(String routeTelegramNumber,
                                String producerName,
                                BigDecimal lossCoefficient,
                                BigDecimal headMass,
                                BigDecimal tailMass,
                                List<AvailableDistribution> distributedHead,
                                List<AvailableDistribution> distributedTail,
                                List<AvailableDistribution> unavailableHead,
                                List<AvailableDistribution> availableHead,
                                List<AvailableDistribution> availableTail) {
        this.selected = false;
        this.disabled = availableHead.isEmpty()
                || availableTail.isEmpty()
                || isNeedToDisable(unavailableHead, availableHead)
                || isNeedToDisable(availableHead, distributedHead);
        this.routeTelegramNumber = routeTelegramNumber;
        this.producerName = producerName;
        this.lossCoefficient = lossCoefficient;
        this.headMass = headMass;
        this.tailMass = tailMass;

        this.distributedHeadValue = getTotal(distributedHead);
        this.distributedTailValue = getTotal(distributedTail);
        this.unavailableHeadValue = getTotal(unavailableHead);
        this.availableHeadValue = getTotal(availableHead);
        this.availableTailValue = getTotal(availableTail);

        this.distributedHead = distributedHead;
        this.distributedTail = distributedTail;
        this.unavailableHead = unavailableHead;
        this.availableHead = availableHead;
        this.availableTail = availableTail;
    }

    private BigDecimal getTotal(List<AvailableDistribution> distributions) {
        return distributions.stream()
                .map(AvailableDistribution::getVolume)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    public List<UUID> getAllAvailableActIds() {
        return Stream.concat(availableHead.stream(), availableTail.stream())
                .map(AvailableDistribution::getActId)
                .collect(Collectors.toList());
    }

    /**
     * Проверяет, необходимо ли заблокировать чекбокс для данного списка актов.
     * <p>
     * Чекбокс блокируется, если хотя бы один акт из {@code listToCheck} имеет:
     * <ul>
     *   <li>дату меньше максимальной даты среди актов в {@code referenceList}</li>
     *   <li>дату, равную максимальной дате среди актов в {@code referenceList}, но номер меньше
     *   максимального номера среди актов с этой датой</li>
     * </ul>
     * </p>
     *
     * @param listToCheck   список актов, который нужно проверить
     * @param referenceList список актов для сравнения
     * @return {@code true}, если чекбокс должен быть заблокирован, иначе {@code false}
     */
    private boolean isNeedToDisable(List<AvailableDistribution> listToCheck,
                                    List<AvailableDistribution> referenceList) {
        return referenceList.stream()
                .max(Comparator.comparing(AvailableDistribution::getDate)
                        .thenComparing(AvailableDistribution::getNumber))
                .map(maxDist ->
                        listToCheck.stream()
                                .anyMatch(ad -> ad.getDate().isBefore(maxDist.getDate())
                                        || (ad.getDate().equals(maxDist.getDate())
                                            && ad.getNumber().compareTo(maxDist.getNumber()) < 0)))
                .orElse(false);
    }
}
