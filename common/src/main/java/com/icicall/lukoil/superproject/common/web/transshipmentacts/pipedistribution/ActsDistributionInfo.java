package com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution;

import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActsDistributionInfo {
    boolean selected;
    boolean disabled;
    Integer planBatchId;
    String routeTelegramNumber;
    BigDecimal lossCoefficient;
    NameHolder producer;
    BigDecimal headMass;
    BigDecimal tailMass;
    BigDecimal routeTelegramRemains;
    BigDecimal distributedHeadValue;
    BigDecimal distributedTailValue;
    BigDecimal unavailableHeadValue;
    BigDecimal availableHeadValue;
    BigDecimal availableTailValue;
    BigDecimal availableForApprovalTailValue;
    List<AvailableDistribution> distributedHead;
    List<AvailableDistribution> distributedTail;
    List<AvailableDistribution> unavailableHead;
    List<AvailableDistribution> availableHead;
    List<AvailableDistribution> availableTail;
    List<AvailableDistribution> availableForApprovalTail;

    public ActsDistributionInfo(String routeTelegramNumber,
                                Integer planBatchId,
                                NameHolder producer,
                                BigDecimal lossCoefficient,
                                BigDecimal headMass,
                                BigDecimal tailMass,
                                BigDecimal routeTelegramRemains,
                                List<AvailableDistribution> distributedHead,
                                List<AvailableDistribution> distributedTail,
                                List<AvailableDistribution> unavailableHead,
                                List<AvailableDistribution> availableHead,
                                List<AvailableDistribution> availableTail,
                                List<AvailableDistribution> availableForApprovalTail) {
        this.selected = false;
        this.disabled = availableHead.isEmpty()
                || availableTail.isEmpty()
                || isNeedToDisable(unavailableHead, availableHead)
                || isNeedToDisable(availableHead, distributedHead)
                || isNeedToDisable(availableTail, availableForApprovalTail)
                || isNeedToDisable(availableForApprovalTail, distributedTail)
                || isNeedToDisable(availableTail, distributedTail)
                || hasRelatedActs(availableHead, AvailableDistribution::getNextActsExists, 2)
                || hasRelatedActsOnNonMinimal(availableHead, AvailableDistribution::getNextActsExists)
                || hasRelatedActs(unavailableHead, AvailableDistribution::getNextActsExists)
                || hasRelatedActs(availableTail, AvailableDistribution::getPreviousActsExists);

        this.routeTelegramNumber = routeTelegramNumber;
        this.planBatchId = planBatchId;
        this.producer = producer;
        this.lossCoefficient = lossCoefficient;
        this.headMass = headMass;
        this.tailMass = tailMass;
        this.routeTelegramRemains = routeTelegramRemains;

        this.distributedHeadValue = getTotal(distributedHead);
        this.distributedTailValue = getTotal(distributedTail);
        this.unavailableHeadValue = getTotal(unavailableHead);
        this.availableHeadValue = getTotal(availableHead);
        this.availableTailValue = getTotal(availableTail);
        this.availableForApprovalTailValue = getTotal(availableForApprovalTail);

        this.distributedHead = distributedHead;
        this.distributedTail = distributedTail;
        this.unavailableHead = unavailableHead;
        this.availableHead = availableHead;
        this.availableTail = availableTail;
        this.availableForApprovalTail = availableForApprovalTail;
    }

    private BigDecimal getTotal(List<AvailableDistribution> distributions) {
        return distributions.stream()
                .map(AvailableDistribution::getVolume)
                .reduce(BigDecimal::add)
                .orElse(null);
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

    private boolean hasRelatedActs(List<AvailableDistribution> distribution,
                                   Function<AvailableDistribution, Boolean> relatedActExtractor) {

        return hasRelatedActs(distribution, relatedActExtractor, 1);
    }

    /**
     * Метод для проверки наличия связанных документов.
     * @param distribution список актов для проверки
     * @param relatedActExtractor функция, извлекающая признак связи
     * @param minCount минимальное количество актов, которые должны иметь связанные документы
     * @return {@code true} если количество актов со связанными документами >= {@code minCount}, иначе {@code false}
     */
    private boolean hasRelatedActs(List<AvailableDistribution> distribution,
                                   Function<AvailableDistribution, Boolean> relatedActExtractor,
                                   int minCount) {

        return distribution.stream()
                .map(relatedActExtractor)
                .filter(Boolean.TRUE::equals)
                .count() >= minCount;
    }

    /**
     * Проверяет, есть ли у не минимальных актов (по дате и номеру) связанные документы.
     * <p>
     * Не минимальными считаются все акты, у которых дата или номер отличаются от минимального.
     * Если хотя бы у одного из таких актов признак связи (например, наличие дочерних или родительских актов)
     * равен {@code true}, метод возвращает {@code true}.
     * </p>
     *
     * @param distributions список актов для проверки
     * @param relatedActExtractor функция, извлекающая признак связи
     * @return {@code true}, если хотя бы у одного не минимального акта есть связанные документы, иначе {@code false}
     */
    private boolean hasRelatedActsOnNonMinimal(List<AvailableDistribution> distributions,
                                               Function<AvailableDistribution, Boolean> relatedActExtractor) {

        return distributions.stream()
                .min(Comparator.comparing(AvailableDistribution::getDate)
                        .thenComparing(AvailableDistribution::getNumber))
                .map(minDist -> distributions.stream()
                        .filter(dist -> !(dist.getDate().equals(minDist.getDate())
                                && dist.getNumber().equals(minDist.getNumber())))
                        .map(relatedActExtractor)
                        .anyMatch(Boolean.TRUE::equals))
                .orElse(false);
    }
}
