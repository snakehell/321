package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionGroup;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildErrorMessage;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildInfoMessage;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidator {
    TransshipmentActService transshipmentActService;

    public TransshipmentActValidatorMessage validateTransshipmentAct(TransshipmentActValidatorHolder holder) {
        TransshipmentActDto transshipmentAct = holder.getTransshipmentAct();

        if (isEmptyPositions(transshipmentAct)) {
            return buildErrorMessage("needAtLeastOnePositionInDocument");
        }

        if (isAllPositionsDeleted(transshipmentAct)) {
            if (transshipmentActService.hasLinkedDocuments(transshipmentAct.getId())) {
                return buildErrorMessage("unableToDeleteRecordThereAreRelatedDocuments");
            }
            return TransshipmentActValidatorMessage.empty();
        }

        if (!allPositionsHaveVolume(transshipmentAct)) {
            return buildErrorMessage("needToFillVolumeForAllPositionsInTransshipmentAct");
        }

        var activePositions = transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .collect(Collectors.toList());

        boolean isOutside = transshipmentAct.getActType().isOutside();

        if (isSeaShipment(transshipmentAct)
                && !isSameNominationPositions(activePositions)
                && (transshipmentAct.isApproved() || isOutside)) {

            return buildErrorMessage("incompatibleNominationPositionsInBillOfLadingPosition");
        }

        if (isOutside) {
            return TransshipmentActValidatorMessage.empty();
        }

        if (transshipmentAct.isApproved()) {
            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                if (!productOilPositionsHaveShipmentsOrSurplus(activePositions)) {
                    return buildErrorMessage("needToFillShipmentOrSurplusForAllPositionsInTransshipmentAct");
                }

                if (isAmountValueNotEqualDocumentValue(transshipmentAct.getDocumentValue(), holder.getAmount())) {
                    return buildErrorMessage("massNetNotEqualToValueDocumentMassNet");
                }

                if (!isAllPositionsHaveUniqueFields(activePositions)) {
                    return buildErrorMessage("allPositionsMustBeUnique");
                }

                var errorMessage = isAllPositionsCorrespondingWithPreviousAct(activePositions);
                if (!errorMessage.isEmpty()) {
                    return errorMessage;
                }

                if (isExceedSurplusVolume(activePositions)) {
                    return buildErrorMessage("sumOfDocumentVolumesExceedsVolumeSurplus");
                }
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL) {
                if (!isAllPlanBatchesFromPositionsHaveSameBusinessOperation(activePositions)) {
                    return buildErrorMessage("thereAreDifferentBusinessOperationsInPlanBatches");
                }

                if (!isAllPositionsHaveUniquePlanBatches(activePositions)) {
                    return buildErrorMessage("allPositionsMustHaveUniquePlanBatches");
                }

                if (!isPresentAnyPrimaryPosition(activePositions)) {
                    return buildErrorMessage("oneOfPositionsMustBePrimary");
                }
            }
        }

        if (!transshipmentAct.isApproved()) {
            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                    && isAmountValueNotEqualDocumentValue(transshipmentAct.getDocumentValue(), holder.getAmount())) {

                return buildInfoMessage("massNetNotEqualToValueDocumentMassNet");
            }
        }

        return TransshipmentActValidatorMessage.empty();
    }

    private boolean productOilPositionsHaveShipmentsOrSurplus(List<TransshipmentActPositionDto> activePositions) {
        return activePositions
                .stream()
                .allMatch(t -> t.getShipment() != null || t.getInventoryPositionSurplus() != null);
    }

    private boolean isAllPositionsDeleted(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(TransshipmentActPositionDto::isDeleted);
    }

    private boolean isEmptyPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions().isEmpty();
    }

    private boolean allPositionsHaveVolume(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .allMatch(t -> t.getAmount() != null);
    }

    private boolean isSameNominationPositions(List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .map(ActPosition::new)
                .distinct()
                .count() < 2;
    }

    private boolean isSeaShipment(TransshipmentActDto transshipmentAct) {
        return transshipmentAct != null
                && transshipmentAct.getActType().getActionType() == ActionType.DISPATCH
                && transshipmentAct.getShipmentCondition().isSea();
    }

    private boolean isAmountValueNotEqualDocumentValue(BigDecimal documentValue, AmountDto amount) {
        return documentValue != null
                && AmountUtils.getVolumeByUomKsssCode(amount, KsssCodeConstants.Uom.TON).compareTo(documentValue) != 0;
    }

    private boolean isAllPositionsHaveUniqueFields(List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .map(TransshipmentActPositionGroup::new)
                .distinct()
                .count() == activePositions.size();
    }

    /**
     * Метод проверяет соответствие поля {@code shipment} и {@code inventoryPositionSurplus}
     * в {@link TransshipmentActPositionDto}
     * с позициями Первичного документа предыдущего плеча {@code previousTransshipmentAct}.
     *
     * @return true - если у позиций Первичного документа поле
     *         {@code previousTransshipmentAct} == null в {@link TransshipmentActPositionDto}
     *         или у всех позиций указанная отгрузка или позиция инвентаризации (излишек)
     *         присутствует в позициях первичного документа предыдущего плеча<br>
     *         иначе false
     */
    private TransshipmentActValidatorMessage isAllPositionsCorrespondingWithPreviousAct(
            List<TransshipmentActPositionDto> activePositions) {
        //TODO investigate approach to improve performance within getting positions data from previous act
        var previousTransshipmentActs = activePositions.stream()
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .filter(Objects::nonNull)
                .map(TransshipmentActDto::getId)
                .map(transshipmentActService::get)
                .collect(Collectors.toList());

        for (TransshipmentActPositionDto pos : activePositions) {
            if (pos.getPreviousTransshipmentAct() == null) {
                continue;
            }

            if (pos.getShipment() != null && pos.getInventoryPositionSurplus() == null) {
                boolean isPresentShipment = validateWithinPreviousAct(
                        previousTransshipmentActs,
                        pos.getPreviousTransshipmentAct(),
                        p -> pos.getShipment().equals(p.getShipment())
                                && Objects.equals(pos.getInventoryPositionSurplus(), p.getInventoryPositionSurplus()));

                if (!isPresentShipment) {
                    return buildErrorMessage("shipmentInActsPositionDoesNotExistInPreviousTransshipmentAct",
                            List.of(pos.getPreviousTransshipmentAct().getNumber()));
                }
            }

            if (pos.getInventoryPositionSurplus() != null && pos.getShipment() == null) {
                boolean isPresentSurplus = validateWithinPreviousAct(
                        previousTransshipmentActs,
                        pos.getPreviousTransshipmentAct(),
                        p -> pos.getInventoryPositionSurplus().equals(p.getInventoryPositionSurplus())
                                && Objects.equals(pos.getShipment(), p.getShipment()));

                if (!isPresentSurplus) {
                    return buildErrorMessage("surplusInActsPositionDoesNotExistInPreviousTransshipmentAct",
                            List.of(pos.getPreviousTransshipmentAct().getNumber()));
                }
            }

            if (pos.getShipment() != null && pos.getInventoryPositionSurplus() != null) {
                boolean isPresentBothFields = validateWithinPreviousAct(
                        previousTransshipmentActs,
                        pos.getPreviousTransshipmentAct(),
                        p -> pos.getShipment().equals(p.getShipment())
                                && pos.getInventoryPositionSurplus().equals(p.getInventoryPositionSurplus()));

                if (!isPresentBothFields) {
                    return buildErrorMessage("shipmentAndSurplusInActsPositionDoesNotExistInPreviousTransshipmentAct",
                            List.of(pos.getPreviousTransshipmentAct().getNumber()));
                }
            }
        }

        return TransshipmentActValidatorMessage.empty();
    }

    private boolean validateWithinPreviousAct(List<TransshipmentActDto> previousActs,
                                              TransshipmentActDto previousAct,
                                              Predicate<TransshipmentActPositionDto> equalityPredicate) {
        return previousActs.stream()
                .filter(prevAct -> prevAct.equals(previousAct))
                .flatMap(prevAct -> prevAct.getPositions()
                        .stream()
                        .filter(prevPos -> !prevPos.isDeleted()))
                .anyMatch(equalityPredicate);
    }

    private boolean isExceedSurplusVolume(List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .filter(position -> position.getInventoryPositionSurplus() != null)
                .collect(Collectors.groupingBy(TransshipmentActPositionDto::getInventoryPositionSurplus))
                .entrySet()
                .stream()
                .anyMatch(entry -> {
                    var surplus = entry.getKey();
                    var actPositionIds = entry.getValue()
                            .stream()
                            .map(TransshipmentActPositionDto::getId)
                            .collect(Collectors.toList());

                    var summedPositionVolumesWithinSurplus = entry.getValue()
                            .stream()
                            .map(TransshipmentActPositionDto::getAmount)
                            .map(AmountDto::getValue)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    var residue = transshipmentActService.getAvailableSurplusVolume(surplus.getId(), actPositionIds)
                            .subtract(summedPositionVolumesWithinSurplus);

                    return residue.compareTo(BigDecimal.ZERO) < 0;
                });
    }

    private boolean isAllPlanBatchesFromPositionsHaveSameBusinessOperation(
            List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .map(TransshipmentActPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .map(PlanBatchDto::getBusinessOperation)
                .distinct()
                .count() == 1;
    }

    private boolean isAllPositionsHaveUniquePlanBatches(
            List<TransshipmentActPositionDto> activePositions) {
        var planBatches = ObjectUtils.extractElementFieldsToCollection(
                activePositions,
                TransshipmentActPositionDto::getPlanBatch,
                HashSet::new);

        if (CollectionUtils.isEmpty(planBatches)) {
            return true;
        }

        return planBatches.size() == activePositions.size();
    }

    private boolean isPresentAnyPrimaryPosition(List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .anyMatch(TransshipmentActPositionDto::isPrimaryPosition);
    }

    @EqualsAndHashCode
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private static class ActPosition implements Serializable {
        LoadingInstructionDto loadingInstruction;
        TankerloadDto tankerload;
        Integer billOfLadingPlanNumber;

        private ActPosition(TankerloadPositionDto tankerloadPosition) {
            this.loadingInstruction = tankerloadPosition.getLoadingInstruction();
            this.tankerload = tankerloadPosition.getTankerload();
            this.billOfLadingPlanNumber = tankerloadPosition.getBillOfLadingPlanNumber();
        }
    }
}
