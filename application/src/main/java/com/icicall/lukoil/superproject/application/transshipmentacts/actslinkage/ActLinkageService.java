package com.icicall.lukoil.superproject.application.transshipmentacts.actslinkage;

import com.icicall.lukoil.superproject.application.transshipmentacts.ActsDistributionInfoQuery;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActDataProvider;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionComparatorProvider;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActComparatorProvider;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfo;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.ActsDistributionInfoSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.pipedistribution.AvailableDistribution;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.utils.Constants.LINKAGE_ERROR_RATE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ActLinkageService {

    TransshipmentActService transshipmentActService;
    TransshipmentActMapper mapper;
    TransshipmentActDataProvider actDataProvider;
    ActsDistributionInfoQuery actsDistributionInfoQuery;
    HeadPositionsRemainsQuery headPositionsRemainsQuery;

    public List<ActsDistributionInfo> getActsDistributionInfo(
            @NonNull ActsDistributionInfoSearchCriteria searchCriteria) {
        return actsDistributionInfoQuery.perform(searchCriteria);
    }

    /**
     * Метод связывает акты "на голове" трубы и "на хвосте".
     * @param  distributionSearchCriteria Критерия для поиска актов связки.
     */
    @Transactional
    public void linkPipeActs(@NonNull ActsDistributionInfoSearchCriteria distributionSearchCriteria) {
        // Повторное получение информации о выбранных к распределению записях
        // Необходимо для того, чтобы наверняка оперировать актуальной информацией при связке
        List<ActsDistributionInfo> distributionInfo = getActsDistributionInfo(distributionSearchCriteria)
                .stream()
                .filter(di -> !di.isDisabled())
                .toList();

        val allActIds = distributionInfo.stream()
                .flatMap(d -> Stream.concat(d.getAvailableHead().stream(), d.getAvailableTail().stream())
                        .map(AvailableDistribution::getActId))
                .collect(Collectors.toSet());

        val searchCriteria = TransshipmentActSearchCriteria.builder()
                .ids(allActIds)
                .build();

        var acts = transshipmentActService.getActs(searchCriteria);

        Set<TransshipmentActDto> allTailActs = new HashSet<>();

        distributionInfo.forEach(d -> {
            // Получаем списки актов, характеризующие доступный к распределению
            // "на голове" и "хвосте" объемы
            var headActs = resolveActGroup(acts, d.getAvailableHead());
            var tailActs = resolveActGroup(acts, d.getAvailableTail());

            BigDecimal lossCoefficient = d.getLossCoefficient();

            // Сортируем неудаленные позиции на голове и считаем их остаток к распределению
            List<TransshipmentActPositionDto> headPositions = headActs.stream()
                    .flatMap(act -> act.getPositions().stream())
                    .filter(p -> !p.isDeleted())
                    .sorted(TransshipmentActPositionComparatorProvider.getHeadActPositionComparator())
                    .collect(Collectors.toList());

            Map<UUID, BigDecimal> headPositionsRemains =
                    headPositionsRemainsQuery.perform(extractIds(headPositions), lossCoefficient);
            headPositions.forEach(p -> p.setRemains(headPositionsRemains.get(p.getId())));

            // Получаем остаток каждого доступного к распределению акта на голове
            headActs.forEach(act -> {
                BigDecimal remains = getActRemains(act, d.getAvailableHead());
                act.setRemains(remains);
            });

            BigDecimal routeTelegramRemains = d.getRouteTelegramRemains();

            for (TransshipmentActDto tail : tailActs) {
                // Задаем остаток для связки акта на хвосте как ["Масса нетто по документу, т" акта на хвосте]
                // - [Сумма "Масса нетто, т" позиций акта на хвосте, содержащих непустое поле "Предыдущее плечо"]
                BigDecimal tailActRemains = tail.getDocumentValue().subtract(
                        getActTotalVolume(tail, p -> p.getPreviousTransshipmentAct() != null));

                // Определяем может ли акт на хвосте быть связан полностью
                if (tailActRemains.compareTo(routeTelegramRemains.add(LINKAGE_ERROR_RATE)) <= 0) {

                    while (tailActRemains.signum() > 0) {
                        for (TransshipmentActPositionDto headPosition : headPositions) {

                            TransshipmentActDto headAct = headPosition.getTransshipmentAct();

                            // В случае, если позиция на голове является последней в рамках акта,
                            // пробуем пересчитать остаток позиции
                            if (isLastPositionByAct(headPosition, headPositions)) {
                                // В случае, если позиция на голове является последней в рамках МП,
                                // увеличиваем остаток позиции до остатка МП
                                if (isLastPositionInRouteTelegram(headPosition, headPositions)) {
                                    headPosition.setRemains(routeTelegramRemains);
                                } else {
                                    // В случае, если позиция на голове не последняя в рамках МП,
                                    // увеличиваем остаток позиции до остатка акта
                                    headPosition.setRemains(headAct.getRemains());
                                }
                            }

                            if (headPosition.getRemains().signum() > 0) {
                                // Пробуем связать акт на хвосте полностью
                                if (tailActRemains.compareTo(headPosition.getRemains().add(LINKAGE_ERROR_RATE)) <= 0) {

                                    processMatchingPosition(headPosition, tail, tailActRemains);

                                    headPosition.setRemains(headPosition.getRemains().subtract(tailActRemains));
                                    headAct.setRemains(headAct.getRemains().subtract(tailActRemains));
                                    routeTelegramRemains = routeTelegramRemains.subtract(tailActRemains);
                                    tailActRemains = BigDecimal.ZERO;

                                    tail.getPositions()
                                            .removeIf(p -> p.getPreviousTransshipmentAct() == null);
                                    break;
                                } else {
                                    // Иначе увеличиваем акт на эту позицию
                                    processMatchingPosition(headPosition, tail, headPosition.getRemains());

                                    tailActRemains = tailActRemains.subtract(headPosition.getRemains());
                                    headAct.setRemains(headAct.getRemains().subtract(headPosition.getRemains()));
                                    routeTelegramRemains = routeTelegramRemains.subtract(headPosition.getRemains());
                                    headPosition.setRemains(BigDecimal.ZERO);
                                }
                            }
                        }
                    }
                } else {
                    break;
                }
            }

            allTailActs.addAll(tailActs);
        });

        saveAllTailActs(allTailActs);
    }

    private List<TransshipmentActDto> resolveActGroup(List<TransshipmentActDto> acts,
                                                      List<AvailableDistribution> distribution) {
        return acts.stream()
                .filter(act -> distribution.stream()
                        .map(AvailableDistribution::getActId)
                        .anyMatch(id -> id.equals(act.getId())))
                .sorted(TransshipmentActComparatorProvider.getActDateNumberComparator())
                .collect(toList());
    }

    private BigDecimal getActRemains(TransshipmentActDto act,
                                     List<AvailableDistribution> availableDistribution) {

        return availableDistribution.stream()
                .filter(ad -> ad.getActId().equals(act.getId()))
                .map(AvailableDistribution::getActRemains)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unable to find act remains in the distribution list"));
    }

    /**
     * Проверяет, является ли текущая позиция последней в рамках своего акта.
     *
     * @param currentPosition проверяемая позиция акта перевалки
     * @param allPositions список всех позиций актов перевалки (упорядоченный)
     * @return true, если позиция последняя в своем акте, иначе false
     */
    private boolean isLastPositionByAct(TransshipmentActPositionDto currentPosition,
                                        List<TransshipmentActPositionDto> allPositions) {

        List<TransshipmentActPositionDto> sameActPositions = allPositions.stream()
                .filter(position -> position.getTransshipmentAct().equals(currentPosition.getTransshipmentAct()))
                .toList();

        return sameActPositions.get(sameActPositions.size() - 1).equals(currentPosition);
    }

    /**
     * Проверяет, является ли текущая позиция последней в рамках всего МП.
     *
     * @param currentPosition проверяемая позиция акта перевалки
     * @param allPositions список всех позиций актов перевалки (упорядоченный)
     * @return true, если позиция последняя в маршрутном поручении, иначе false
     */
    private boolean isLastPositionInRouteTelegram(TransshipmentActPositionDto currentPosition,
                                                  List<TransshipmentActPositionDto> allPositions) {

        return allPositions.get(allPositions.size() - 1).equals(currentPosition);
    }

    private BigDecimal getActTotalVolume(TransshipmentActDto act,
                                         Predicate<TransshipmentActPositionDto> positionPredicate) {
        return act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .filter(positionPredicate)
                .map(TransshipmentActPositionDto::getAmount)
                .map(AmountDto::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Проверяет, есть ли в акте на хвосте позиция с той же отгрузкой и излишком
     * и актом на голове в поле "Номер документа предыдущего плеча".
     *
     * @param headPosition позиция акта на голове
     * @param tailAct акт на хвосте
     * @return Optional с найденной позицией, либо пустой Optional, если соответствие не найдено
     */
    private Optional<TransshipmentActPositionDto> findMatchingPosition(TransshipmentActPositionDto headPosition,
                                                                       TransshipmentActDto tailAct) {

        return tailAct.getPositions()
                .stream()
                .filter(p -> Objects.equals(p.getShipment(), headPosition.getShipment())
                        && Objects.equals(p.getInventoryPositionSurplus(), headPosition.getInventoryPositionSurplus())
                        && Objects.equals(p.getPreviousTransshipmentAct(), headPosition.getTransshipmentAct()))
                .findFirst();
    }

    /**
     * Добавляет указанный объем к позиции в акте на хвосте.
     * 1. Ищет в акте на хвосте позицию, соответствующую позиции акта на голове.
     * 2. Если такая позиция найдена, увеличивает её объем на заданное значение.
     * 3. Если позиция не найдена, создает новую позицию в акте на хвосте с указанным объемом.
     *
     * @param headPosition позиция акта на голове для поиска соответствия.
     * @param tail акт на хвосте, в котором ищется и обновляется позиция.
     * @param amountToAdd объем, который нужно добавить к найденной или созданной позиции.
     */
    private void processMatchingPosition(TransshipmentActPositionDto headPosition,
                                         TransshipmentActDto tail,
                                         BigDecimal amountToAdd) {

        var matchingPositionOpt = findMatchingPosition(headPosition, tail);
        if (matchingPositionOpt.isPresent()) {
            // Пробуем добавить объем в существующую позицию
            TransshipmentActPositionDto matchingPosition = matchingPositionOpt.get();

            AmountDto newTailAmount = AmountDto.builder()
                    .value(matchingPosition.getAmount().getValue().add(amountToAdd))
                    .uom(matchingPosition.getAmount().getUom())
                    .build();

            tail.getPositions()
                    .stream()
                    .filter(p -> p.equals(matchingPosition))
                    .forEach(p -> p.setAmount(newTailAmount));
        } else {
            // Если подходящей позиции нет, создаем в акте на хвосте новую позицию
            tail.getPositions()
                    .add(actDataProvider.createTailPosition(headPosition, tail, amountToAdd));
        }
    }

    private void saveAllTailActs(Set<TransshipmentActDto> allTailActs) {
        allTailActs.stream()
                .peek(tailAct -> {
                    AmountDto amount = AmountDto.builder()
                            .value(getActTotalVolume(tailAct, p -> true))
                            .uom(tailAct.getAmount().getUom())
                            .build();
                    tailAct.setAmount(amount);
                })
                .map(mapper::mapToEntity)
                .forEach(transshipmentActService::save);
    }
}
