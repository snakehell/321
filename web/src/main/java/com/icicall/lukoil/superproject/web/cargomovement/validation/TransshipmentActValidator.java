package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildErrorMessage;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildInfoMessage;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidator {
    TransshipmentActService transshipmentActService;

    public TransshipmentActValidatorMessage validateTransshipmentAct(TransshipmentActDto transshipmentAct) {
        if (isEmptyPositions(transshipmentAct)) {
            return buildErrorMessage("needAtLeastOnePositionInTransshipmentAct");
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
                if (!productOilPositionsHaveShipments(activePositions)) {
                    return buildErrorMessage("needToFillShipmentForAllPositionsInTransshipmentAct");
                }

                if (isAmountValueNotEqualDocumentValue(transshipmentAct)) {
                    return buildErrorMessage("massNetNotEqualToValueDocumentMassNet");
                }

                if (!isAllPositionsHaveUniqueShipments(activePositions)) {
                    return buildErrorMessage("allPositionsMustHaveUniqueShipments");
                }

                var errorMessage = isAllPositionsHaveShipmentFieldCorrespondingWithPreviousAct(activePositions);
                if (!errorMessage.isEmpty()) {
                    return errorMessage;
                }
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL) {
                if (!isAllPlanBatchesFromPositionsHaveSameBusinessOperation(activePositions)) {
                    return buildErrorMessage("thereAreDifferentBusinessOperationsInPlanBatches");
                }

                if (!isAllPositionsHaveUniquePlanBatches(activePositions)) {
                    return buildErrorMessage("allPositionsMustHaveUniquePlanBatches");
                }
            }
        }

        if (!transshipmentAct.isApproved()) {
            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                    && isAmountValueNotEqualDocumentValue(transshipmentAct)) {

                return buildInfoMessage("massNetNotEqualToValueDocumentMassNet");
            }
        }

        return TransshipmentActValidatorMessage.empty();
    }

    private boolean productOilPositionsHaveShipments(List<TransshipmentActPositionDto> activePositions) {
        return activePositions
                .stream()
                .allMatch(t -> t.getShipment() != null);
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

    private boolean isAmountValueNotEqualDocumentValue(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getDocumentValue() != null
                && AmountUtils.getVolumeByUomKsssCode(transshipmentAct.getAmount(), KsssCodeConstants.Uom.TON)
                    .compareTo(transshipmentAct.getDocumentValue()) != 0;
    }

    private boolean isAllPositionsHaveUniqueShipments(List<TransshipmentActPositionDto> activePositions) {

        @EqualsAndHashCode
        @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
        class UniqueGroup {
            UUID shipmentId;
            String containerNumber;
            UUID previousActId;

            UniqueGroup(TransshipmentActPositionDto position) {
                this.shipmentId = extractField(position.getShipment(), ShipmentDto::getId);
                this.containerNumber = position.getContainerNumber();
                this.previousActId = extractField(position.getPreviousTransshipmentAct(), TransshipmentActDto::getId);
            }
        }

        return activePositions.stream()
                .map(UniqueGroup::new)
                .distinct()
                .count() == activePositions.size();
    }

    /**
     * Метод проверяет соответствие поля {@code shipment} в {@link TransshipmentActPositionDto}
     * с позициями Первичного документа предыдущего плеча {@code previousTransshipmentAct}.
     *
     * @return true - если у позиций Первичного документа поле
     *         {@code previousTransshipmentAct} == null в {@link TransshipmentActPositionDto}
     *         или у всех позиций указанная отгрузка
     *         присутствует в позициях первичного документа предыдущего плеча<br>
     *         иначе false
     */
    private TransshipmentActValidatorMessage isAllPositionsHaveShipmentFieldCorrespondingWithPreviousAct(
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

            boolean isPresentShipmentInPreviousAct = previousTransshipmentActs.stream()
                    .filter(prevAct -> prevAct.equals(pos.getPreviousTransshipmentAct()))
                    .flatMap(prevAct -> prevAct.getPositions().stream())
                    .map(TransshipmentActPositionDto::getShipment)
                    .collect(Collectors.toSet())
                    .contains(pos.getShipment());

            if (!isPresentShipmentInPreviousAct) {
                return buildErrorMessage("shipmentInActsPositionDoesNotExistInPreviousTransshipmentAct",
                        List.of(pos.getPreviousTransshipmentAct().getNumber()));
            }
        }

        return TransshipmentActValidatorMessage.empty();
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
