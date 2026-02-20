package com.icicall.lukoil.superproject.web.cargomovement.validation;

import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.transshipmentactpositions.TransshipmentActPositionGroup;
import com.icicall.lukoil.superproject.common.utils.PlanBatchTypeUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.QualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchExportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import com.icicall.lukoil.superproject.web.utils.DocumentInfoNamingHelper;
import com.icicall.lukoil.superproject.web.utils.ShipmentNamingHelper;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActNamingHelper;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_NOT_TRANSPORTABLE_COM_OIL_PIPE_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_NOT_TRANSPORTABLE_COM_OIL_RAILWAY_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_NOT_TRANSPORTABLE_COM_OIL_SEA_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_TRANSPORTABLE_COM_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.BusinessOperation.INTERNAL_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.CFR;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.SupplyConditionKsss.FOB;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.QualityIndicator.BARREL_ROUNDING_MODE;
import static com.icicall.lukoil.superproject.common.web.enums.TransferStatus.ACTUAL_VERSION_NOT_SENT;
import static com.icicall.lukoil.superproject.common.web.enums.TransferStatus.UNAVAILABLE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildErrorMessage;
import static com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage.buildInfoMessage;
import static com.icicall.lukoil.superproject.web.utils.AmountUtils.findAdditionalAmount;
import static java.util.stream.Collectors.toList;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActValidator {

    private static final int MAX_CONTAINER_NUMBER_LENGTH = 11;

    TransshipmentActService transshipmentActService;
    PlanBatchService planBatchService;
    InventoryService inventoryService;
    ShipmentService shipmentService;
    TransshipmentActNamingHelper transshipmentActNamingHelper;
    DocumentInfoNamingHelper documentInfoNamingHelper;
    ShipmentNamingHelper shipmentNamingHelper;
    TransportHubService transportHubService;
    ResourceBundle applicationBundle;

    public List<TransshipmentActValidatorMessage> validateTransshipmentAct(TransshipmentActValidatorHolder holder) {
        TransshipmentActDto transshipmentAct = holder.getTransshipmentAct();
        List<TransshipmentActValidatorMessage> messages = new ArrayList<>();

        if (isEmptyPositions(transshipmentAct)) {
            messages.add(buildErrorMessage("needAtLeastOnePositionInDocument"));
            return messages;
        }

        if (isAllPositionsDeleted(transshipmentAct)) {
            if (transshipmentActService.hasLinkedDocuments(transshipmentAct.getId())) {
                messages.add(buildErrorMessage("unableToDeleteRecordThereAreRelatedDocuments"));
                return messages;
            }

            if (transshipmentAct.getApprovalStatus() == ApprovalStatus.APPROVED
                    && !transshipmentActService.hasEverBeenIntegrated(transshipmentAct.getId())) {

                messages.add(buildErrorMessage("unableTransferringRecordsToApprovedStatusBeforeFirstIntegration"));
                return messages;
            }
            return messages;
        }

        if (!allPositionsHaveAmount(transshipmentAct)) {
            messages.add(buildErrorMessage("needToFillAmountForAllPositionsInTransshipmentAct"));
            return messages;
        }

        var activePositions = transshipmentAct.getPositions()
                .stream()
                .filter(pos -> !pos.isDeleted())
                .collect(Collectors.toList());

        boolean isOutside = transshipmentAct.getActType().isOutside();

        if (isSeaShipment(transshipmentAct)) {
            if (!isSameNominationPositions(activePositions) && (transshipmentAct.isApproved() || isOutside)) {
                messages.add(buildErrorMessage("incompatibleNominationPositionsInBillOfLadingPosition"));
                return messages;
            }

            if (transshipmentAct.isApproved()) {
                if (isStampDateBeforeActDate(transshipmentAct)) {
                    messages.add(buildErrorMessage("cargoManifestStampDateShouldBeBiggerOrEqualToActDate"));
                    return messages;
                }

                if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                    if (holder.getGrossValue() != null && !isPresentAnyPrimaryPosition(activePositions)) {
                        messages.add(buildErrorMessage("oneOfPositionsMustBePrimary"));
                        return messages;
                    }

                    if (!isValidMassesConsideringHumidity(holder.getVolumeWeightRecalculationParams(),
                            holder.getGrossValue(), holder.getAmount().getValue())) {
                        messages.add(buildErrorMessage("grossAndNetMassDoNotCorrespondToTheHumidityParameters"));
                        return messages;
                    }
                }
            }
        }

        if (transshipmentAct.isApproved()) {
            String previousDocumentDatesValidationResult = validatePreviousDocumentDates(transshipmentAct);
            if (!StringUtils.isBlank(previousDocumentDatesValidationResult)) {
                messages.add(buildErrorMessage("documentDateIsLessThanPreviousDocuments",
                        previousDocumentDatesValidationResult));
                return messages;
            }

            String nextDocumentDatesValidationResult = validateNextDocumentDates(transshipmentAct);
            if (!StringUtils.isBlank(nextDocumentDatesValidationResult)) {
                messages.add(buildErrorMessage("documentDateIsGreaterThanNextDocuments",
                        nextDocumentDatesValidationResult));
                return messages;
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL) {
                if (!isValidQualitativeOilCharacteristics(holder.getVolumeWeightRecalculationParams())) {
                    messages.add(buildErrorMessage("allFieldsInQualitativeCharacteristicsMustBeFilledOrEmpty"));
                    return messages;
                }
            }
        }

        if (!isOutside) {
            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                if (productOilPositionsHaveBothShipmentsAndSurplus(activePositions)) {
                    messages.add(buildErrorMessage("bothShipmentsAndSurplusAreFilled"));
                    return messages;
                }

                if (transshipmentAct.getActType().isReceipt()
                        && hasAnySurplusPositionWithoutPreviousDocument(activePositions)) {

                    messages.add(buildErrorMessage("needToFillActNumberPreviousForAllPositionsWithSurplus"));
                    return messages;
                }
            }

            if (transshipmentAct.isApproved()) {
                if (isDestinationPointMissing(transshipmentAct)) {
                    messages.add(buildErrorMessage(
                            "fieldNotFilledIn", applicationBundle.getString("destinationPoint")));
                    return messages;
                }

                String transferringValidationResult = validateTransferring(transshipmentAct);
                if (!StringUtils.isBlank(transferringValidationResult)) {
                    messages.add(buildErrorMessage("previousDocumentsHaveNotBeenExported",
                            transferringValidationResult));
                    return messages;
                }

                if (isNeedToFillTanker(transshipmentAct)) {
                    messages.add(buildErrorMessage("needToFillTanker"));
                    return messages;
                }

                if (isNeedToFillVehicleNumber(transshipmentAct)) {
                    messages.add(buildErrorMessage("needToFillVehicleNumber"));
                    return messages;
                }

                if (!isValidTransshipmentPointInPreviousDocuments(transshipmentAct, activePositions)) {
                    messages.add(buildErrorMessage(
                            "transshipmentPointOfCurrentAndPreviousDocumentsMustBeLocatedAtSameTransportHubUnit")
                    );
                }

                if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                    if (!productOilPositionsHaveShipmentsOrSurplus(activePositions)) {
                        messages.add(buildErrorMessage("needToFillShipmentOrSurplusForAllPositionsInTransshipmentAct"));
                        return messages;
                    }

                    SupplyConditionDto supplyCondition = transshipmentAct.getSalesContractSupplyCondition();
                    boolean tankerloadRequired = supplyCondition == null
                            || List.of(FOB, CFR).contains(supplyCondition.getCode());

                    if (isSeaShipment(transshipmentAct)
                            && tankerloadRequired
                            && !isFilledWithSameTankerloadPositions(activePositions)) {
                        messages.add(buildErrorMessage("allBillOfLadingPositionsMushReferToOnlyOneTankerloadPosition"));
                        return messages;
                    }

                    if (isAmountValueNotEqualDocumentValue(transshipmentAct.getDocumentValue(), holder.getAmount())) {
                        messages.add(buildErrorMessage("massNetNotEqualToValueDocumentMassNet"));
                        return messages;
                    }

                    if (isContainerNumberTooLong(activePositions, MAX_CONTAINER_NUMBER_LENGTH)) {
                        messages.add(buildErrorMessage("tooLongContainerNumberLength",
                                String.valueOf(MAX_CONTAINER_NUMBER_LENGTH)));

                        return messages;
                    }

                    if (!isAllPositionsHaveUniqueFields(activePositions)) {
                        messages.add(buildErrorMessage("allPositionsMustBeUnique"));
                        return messages;
                    }

                    var errorMessage = isAllPositionsCorrespondingWithPreviousAct(activePositions);
                    if (!errorMessage.isEmpty()) {
                        messages.add(errorMessage);
                        return messages;
                    }

                    if (transshipmentAct.getActType().isDispatch() && isExceedSurplusVolume(activePositions)) {
                        messages.add(buildErrorMessage("sumOfDocumentVolumesExceedsVolumeSurplus"));
                        return messages;
                    }

                    if (hasDeletedShipments(activePositions)) {
                        messages.add(buildErrorMessage("allPositionsMustContainNonDeletedShipments"));
                        return messages;
                    }
                }

                if (transshipmentAct.getCargoType() == CargoType.OIL) {
                    if (!isAllPlanBatchesFromPositionsHaveSameBusinessOperation(activePositions)) {
                        messages.add(buildErrorMessage("thereAreDifferentBusinessOperationsInPlanBatches"));
                        return messages;
                    }

                    if (!isAllPositionsHaveUniquePlanBatches(activePositions)) {
                        messages.add(buildErrorMessage("allPositionsMustHaveUniquePlanBatches"));
                        return messages;
                    }

                    if (!isPresentAnyPrimaryPosition(activePositions)) {
                        messages.add(buildErrorMessage("oneOfPositionsMustBePrimary"));
                        return messages;
                    }

                    if (isSeaShipment(transshipmentAct)
                            && isPresentAnyCommissionOilPlanBatchWithTransportation(activePositions)
                            && !isAllPositionsHaveMassGost(activePositions)) {

                        messages.add(buildErrorMessage("needToFillMassGostForAllPositionsInTransshipmentAct"));
                        return messages;
                    }

                    val planBatchesMassCorrespondValidationResult = validatePlanBatchesMassCorrespond(transshipmentAct);
                    if (!StringUtils.isBlank(planBatchesMassCorrespondValidationResult)) {
                        messages.add(buildErrorMessage(
                                "planBatchesMassWasExceeded", planBatchesMassCorrespondValidationResult));
                        return messages;
                    }
                }
            }

            if (!transshipmentAct.isApproved()) {
                if (isDestinationPointMissing(transshipmentAct)) {
                    messages.add(buildInfoMessage("fieldNotFilledIn", applicationBundle.getString("destinationPoint")));
                }

                if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                    if (isAmountValueNotEqualDocumentValue(transshipmentAct.getDocumentValue(), holder.getAmount())) {
                        messages.add(buildInfoMessage("massNetNotEqualToValueDocumentMassNet"));
                    }

                    if (isContainerNumberTooLong(activePositions, MAX_CONTAINER_NUMBER_LENGTH)) {
                        messages.add(buildInfoMessage("tooLongContainerNumberLength",
                                String.valueOf(MAX_CONTAINER_NUMBER_LENGTH)));
                    }
                }

                if (transshipmentAct.getCargoType() == CargoType.OIL) {
                    val planBatchesMassCorrespondValidationResult = validatePlanBatchesMassCorrespond(transshipmentAct);

                    if (!StringUtils.isBlank(planBatchesMassCorrespondValidationResult)) {
                        messages.add(buildInfoMessage(
                                "planBatchesMassWasExceeded", planBatchesMassCorrespondValidationResult));
                    }
                }

                if (isNeedToFillTanker(transshipmentAct)) {
                    messages.add(buildInfoMessage("needToFillTanker"));
                }

                if (isNeedToFillVehicleNumber(transshipmentAct)) {
                    messages.add(buildInfoMessage("needToFillVehicleNumber"));
                }

                if (!isValidTransshipmentPointInPreviousDocuments(transshipmentAct, activePositions)) {
                    messages.add(buildInfoMessage(
                            "transshipmentPointOfCurrentAndPreviousDocumentsMustBeLocatedAtSameTransportHubUnit")
                    );
                }
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT) {
                if (isExistsAct(transshipmentAct)) {
                    messages.add(buildInfoMessage("primaryDocumentAlreadyExist",
                            transshipmentActNamingHelper.getName(transshipmentAct)));
                }
            }
        }

        if (isSeaShipment(transshipmentAct)
                && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT
                && !isValidMassesConsideringHumidity(holder.getVolumeWeightRecalculationParams(),
                        holder.getGrossValue(), holder.getAmount().getValue())) {
            messages.add(buildInfoMessage("grossAndNetMassDoNotCorrespondToTheHumidityParameters"));
        }

        if (isNecessaryToCheckCertificateOfOriginData(transshipmentAct)) {
            messages.add(buildInfoMessage("necessaryToCheckCertificateOfOriginData",
                    transshipmentActNamingHelper.getName(transshipmentAct)));
        }

        if (isSeaShipment(transshipmentAct)
                && !transshipmentAct.isApproved()
                && isStampDateBeforeActDate(transshipmentAct)) {
            messages.add(buildInfoMessage("cargoManifestStampDateShouldBeBiggerOrEqualToActDate"));
        }

        if (!transshipmentAct.isApproved()) {
            String previousDocumentDatesValidationResult = validatePreviousDocumentDates(transshipmentAct);
            if (!StringUtils.isBlank(previousDocumentDatesValidationResult)) {
                messages.add(buildInfoMessage("documentDateIsLessThanPreviousDocuments",
                        previousDocumentDatesValidationResult));
            }

            String nextDocumentDatesValidationResult = validateNextDocumentDates(transshipmentAct);
            if (!StringUtils.isBlank(nextDocumentDatesValidationResult)) {
                messages.add(buildInfoMessage("documentDateIsGreaterThanNextDocuments",
                        nextDocumentDatesValidationResult));
            }

            if (transshipmentAct.getCargoType() == CargoType.OIL) {
                if (!isValidQualitativeOilCharacteristics(holder.getVolumeWeightRecalculationParams())) {
                    messages.add(buildInfoMessage("allFieldsInQualitativeCharacteristicsMustBeFilledOrEmpty"));
                }
            }
        }

        return messages;
    }

    private boolean isValidMassesConsideringHumidity(List<VolumeWeightRecalculationParamDto> qualityIndicators,
                                                     BigDecimal actGrossValue,
                                                     BigDecimal actTonValue) {
        val actualHumidity = getVolumeRecalculationParamValue(qualityIndicators, QualityIndicator.ACTUAL_HUMIDITY);
        val reducedHumidity = getVolumeRecalculationParamValue(qualityIndicators, QualityIndicator.REDUCED_HUMIDITY);

        if (actGrossValue == null || actualHumidity == null || reducedHumidity == null) {
            return true;
        }

        val errorRate = BigDecimal.valueOf(0.001);

        return actGrossValue.multiply(HUNDRED.subtract(actualHumidity))
                .divide(HUNDRED.subtract(reducedHumidity), 3, RoundingMode.HALF_UP)
                .subtract(actTonValue)
                .abs()
                .compareTo(errorRate) <= 0;
    }

    private BigDecimal getVolumeRecalculationParamValue(
            List<VolumeWeightRecalculationParamDto> volumeWeightRecalculationParams, QualityIndicator indicator) {

        return volumeWeightRecalculationParams.stream()
                .filter(param -> param.getQualityIndicator() == indicator)
                .findFirst()
                .map(VolumeWeightRecalculationParamDto::getValue)
                .orElse(null);
    }

    private boolean isStampDateBeforeActDate(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getAdditionalDocuments()
                .stream()
                .anyMatch(d -> d.getType() == AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE
                        && d.getStampDate().isBefore(transshipmentAct.getDate()));
    }

    private boolean isNecessaryToCheckCertificateOfOriginData(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.isApproved()
                && !isAllPositionsDeleted(transshipmentAct)
                && transshipmentActService.matchesCertificateOfOriginTypeCondition(transshipmentAct);
    }

    private boolean productOilPositionsHaveBothShipmentsAndSurplus(List<TransshipmentActPositionDto> activePositions) {
        return isAnyPositionMatchPredicate(
                activePositions, t -> t.getShipment() != null && t.getInventoryPositionSurplus() != null);
    }

    private boolean hasAnySurplusPositionWithoutPreviousDocument(List<TransshipmentActPositionDto> activePositions) {
        return activePositions.stream()
                .filter(p -> p.getInventoryPositionSurplus() != null)
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .anyMatch(Objects::isNull);
    }

    private boolean productOilPositionsHaveShipmentsOrSurplus(List<TransshipmentActPositionDto> activePositions) {
        return isAllPositionsMatchPredicate(
                activePositions, t -> t.getShipment() != null || t.getInventoryPositionSurplus() != null);
    }

    private boolean isFilledWithSameTankerloadPositions(List<TransshipmentActPositionDto> activePositions) {
        return isAllPositionsMatchPredicate(
                activePositions, TransshipmentActPositionDto::getTankerloadPosition, Objects::nonNull)
                && activePositions.stream()
                    .map(TransshipmentActPositionDto::getTankerloadPosition)
                    .distinct()
                    .count() == 1;
    }

    private boolean isAllPositionsDeleted(TransshipmentActDto transshipmentAct) {
        return isAllPositionsMatchPredicate(transshipmentAct.getPositions(), TransshipmentActPositionDto::isDeleted);
    }

    private boolean isExistsAct(TransshipmentActDto act) {
        var searchCriteriaBuilder = TransshipmentActSearchCriteria.builder()
                .excludedTransshipmentActId(act.getId())
                .number(act.getNumber())
                .actDate(act.getDate())
                .cargoType(act.getCargoType())
                .actTypeId(act.getActType().getId())
                .shipmentConditionId(act.getShipmentCondition().getId())
                .transshipmentPointId(act.getTransshipmentPoint().getId())
                .onlyActive(true);

        Optional.ofNullable(act.getDestinationPoint())
                .map(RouteNodeDto::getId)
                .map(List::of)
                .ifPresentOrElse(
                        searchCriteriaBuilder::destinationPointIds,
                        () -> searchCriteriaBuilder.emptyDestinationPoint(true));

        if (act.getTanker() != null) {
            Optional.ofNullable(act.getTanker())
                    .map(TankerDto::getId)
                    .ifPresentOrElse(
                            searchCriteriaBuilder::tankerId,
                            () -> searchCriteriaBuilder.emptyTanker(true));
        } else {
            Optional.ofNullable(act.getVehicleNumber())
                    .ifPresentOrElse(
                            searchCriteriaBuilder::vehicleNumber,
                            () -> searchCriteriaBuilder.emptyVehicleNumber(true));
        }

        return transshipmentActService.isExists(searchCriteriaBuilder.build());
    }

    private boolean isEmptyPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions().isEmpty();
    }

    private boolean allPositionsHaveAmount(TransshipmentActDto transshipmentAct) {
        return isAllPositionsMatchPredicate(transshipmentAct.getPositions(), t -> t.getAmount() != null);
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
                && transshipmentAct.getActType().isDispatch()
                && transshipmentAct.getShipmentCondition().isSea();
    }

    private boolean isAmountValueNotEqualDocumentValue(BigDecimal documentValue, AmountDto amount) {
        return documentValue != null
                && AmountUtils.getVolumeByUomKsssCode(amount, KsssCodeConstants.Uom.TON).compareTo(documentValue) != 0;
    }

    private boolean isContainerNumberTooLong(List<TransshipmentActPositionDto> activePositions,
                                             int maxLength) {

        return isAnyPositionMatchPredicate(activePositions,
                TransshipmentActPositionDto::getContainerNumber,
                number -> number != null && number.length() > maxLength);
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
                            pos.getPreviousTransshipmentAct().getNumber());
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
                            pos.getPreviousTransshipmentAct().getNumber());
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
                            pos.getPreviousTransshipmentAct().getNumber());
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
                .filter(position -> position.getPreviousTransshipmentAct() == null)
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

                    return residue.signum() < 0;
                });
    }

    private boolean hasDeletedShipments(List<TransshipmentActPositionDto> activePositions) {
        Set<UUID> shipmentIds = extractElementFieldsToCollection(activePositions,
                TransshipmentActPositionDto::getShipment,
                ShipmentDto::getId,
                HashSet::new);

        return !shipmentIds.isEmpty()
                && !shipmentService.getDeletedShipments(shipmentIds).isEmpty();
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

        boolean disableUniquePlanBatchCheck = planBatches.stream()
                .map(PlanBatchDto::getBusinessOperation)
                .anyMatch(b -> b.getPlanBatchType() == PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION
                        && b.getShipmentCondition().isPipe()
                        && b.getMarket() == Market.EXPORT);

        if (CollectionUtils.isEmpty(planBatches) || disableUniquePlanBatchCheck) {
            return true;
        }

        return planBatches.size() == activePositions.size();
    }

    private boolean isPresentAnyPrimaryPosition(List<TransshipmentActPositionDto> activePositions) {
        return isAnyPositionMatchPredicate(activePositions, TransshipmentActPositionDto::isPrimaryPosition);
    }

    private boolean isPresentAnyCommissionOilPlanBatchWithTransportation(
            List<TransshipmentActPositionDto> activePositions) {
        return isAnyPositionMatchPredicate(
                activePositions,
                TransshipmentActPositionDto::getPlanBatch,
                PlanBatchTypeUtils::isCommissionOilWithTransportationBySea);
    }

    private boolean isAllPositionsHaveMassGost(List<TransshipmentActPositionDto> activePositions) {
        return isAllPositionsMatchPredicate(
                activePositions,
                ap -> findAdditionalAmount(ap.getAdditionalAmounts(), KsssCodeConstants.Uom.TON)
                        .isPresent());
    }

    private String validatePlanBatchesMassCorrespond(TransshipmentActDto act) {
        List<TransshipmentActPositionDto> positionsToValidate = act.getPositions()
                .stream()
                .filter(p -> !p.isDeleted() && isPositionShouldBeValidatedByCorrespondingToPbVolume(p))
                .collect(toList());

        List<UUID> positionsIdsToExclude = positionsToValidate
                .stream()
                .map(TransshipmentActPositionDto::getId)
                .collect(toList());

        List<PlanBatchDto> planBatches = positionsToValidate
                .stream()
                .map(TransshipmentActPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .collect(toList());

        if (positionsToValidate.isEmpty()) {
            return null;
        }

        val positionsGroupedByPlanBatch = transshipmentActService.getPositionsGroupedByPlanBatch(
                act.getActType(), act.getTransshipmentPoint(), planBatches, positionsIdsToExclude);

        StringJoiner joiner = new StringJoiner(", ");

        for (TransshipmentActPositionDto position : positionsToValidate) {
            PlanBatchDto planBatch = position.getPlanBatch();

            BigDecimal volumeDifference = countVolumeDifference(
                    planBatch,
                    position,
                    positionsGroupedByPlanBatch.get(planBatch));

            if (volumeDifference.signum() == -1) {
                joiner.add(position.getPlanBatch().getId().toString());
            }
        }

        return joiner.toString();
    }

    /**
     * Метод позволяет провести валидацию качественных характеристик по нефти.
     * <br>
     * Условие валидных качественных характеристик: они должны быть либо все заполнены, либо все должны быть пустыми.
     */
    private boolean isValidQualitativeOilCharacteristics(List<VolumeWeightRecalculationParamDto> qualityIndicators) {
        val oilIndicatorsCount = qualityIndicators.stream()
                .filter(param -> param.getQualityIndicator().getCargoType() == CargoType.OIL
                        && param.getQualityIndicator() != BARREL_ROUNDING_MODE)
                .count();

        return oilIndicatorsCount == 0
                || oilIndicatorsCount == QualityIndicator.getIndicatorsBy(CargoType.OIL, List.of(BARREL_ROUNDING_MODE))
                .size();
    }

    private String validateTransferring(TransshipmentActDto transshipmentAct) {
        return Stream.of(validatePlanBatchesTransferring(transshipmentAct),
                        validatePreviousActsTransferring(transshipmentAct),
                        validateInventoriesTransferring(transshipmentAct))
                .filter(s -> !StringUtils.isBlank(s))
                .collect(Collectors.joining("; "));
    }

    private String validatePlanBatchesTransferring(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> true,
                TransshipmentActPositionDto::getPlanBatch,
                ids -> planBatchService.getExportDetails(ids, List.of(ACTUAL_VERSION_NOT_SENT, UNAVAILABLE)),
                PlanBatchExportDto::getEntityId,
                "batches");
    }

    private String validatePreviousActsTransferring(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> true,
                TransshipmentActPositionDto::getPreviousTransshipmentAct,
                ids -> transshipmentActService.getDocumentInfo(TransshipmentActSearchCriteria.builder()
                        .ids(ids)
                        .approvalStatus(ApprovalStatus.DRAFT)
                        .build()),
                transshipmentActNamingHelper::getName,
                "transshipmentActs");
    }

    private String validateInventoriesTransferring(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> true,
                TransshipmentActPositionDto::getInventoryPositionSurplus,
                ids -> inventoryService.getDocumentInfo(InventorySearchCriteria.builder()
                        .positionIds(ids)
                        .approvalStatus(ApprovalStatus.DRAFT)
                        .build()),
                documentInfoNamingHelper::getName,
                "inventoryActs");
    }

    private String validatePreviousDocumentDates(TransshipmentActDto transshipmentAct) {
        return Stream.of(validateShipmentDates(transshipmentAct),
                        validateInventoryDates(transshipmentAct),
                        validatePreviousActDates(transshipmentAct))
                .filter(s -> !StringUtils.isBlank(s))
                .collect(Collectors.joining("; "));
    }

    private String validateShipmentDates(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> !position.isDeleted() && position.getPreviousTransshipmentAct() == null,
                TransshipmentActPositionDto::getShipment,
                ids -> shipmentService.getDocumentInfo(ShipmentSearchCriteria.builder()
                        .ids(ids)
                        .shipmentDateAfter(transshipmentAct.getDate())
                        .build()),
                shipmentNamingHelper::getShipmentShortName,
                "primaryShipments");
    }

    private String validateInventoryDates(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> !position.isDeleted() && position.getPreviousTransshipmentAct() == null,
                TransshipmentActPositionDto::getInventoryPositionSurplus,
                ids -> inventoryService.getDocumentInfo(InventorySearchCriteria.builder()
                        .positionIds(ids)
                        .dateAfter(transshipmentAct.getDate())
                        .build()),
                documentInfoNamingHelper::getName,
                "inventoryActs");
    }

    private String validatePreviousActDates(TransshipmentActDto transshipmentAct) {
        return buildValidationMessage(
                transshipmentAct,
                position -> !position.isDeleted() && position.getPreviousTransshipmentAct() != null,
                TransshipmentActPositionDto::getPreviousTransshipmentAct,
                ids -> transshipmentActService.getDocumentInfo(TransshipmentActSearchCriteria.builder()
                        .ids(ids)
                        .dateAfter(transshipmentAct.getDate())
                        .build()),
                transshipmentActNamingHelper::getName,
                "transshipmentActs");
    }

    private String validateNextDocumentDates(TransshipmentActDto transshipmentAct) {
        return Stream.of(validateNextActDates(transshipmentAct),
                        validateShortageAllocationDates(transshipmentAct))
                .filter(s -> !StringUtils.isBlank(s))
                .collect(Collectors.joining("; "));
    }

    private String validateNextActDates(TransshipmentActDto transshipmentAct) {
        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .previousActIds(List.of(transshipmentAct.getId()))
                .onlyActive(true)
                .dateBefore(transshipmentAct.getDate())
                .build();

        return transshipmentActService.getDocumentInfo(searchCriteria)
                .stream()
                .map(transshipmentActNamingHelper::getName)
                .distinct()
                .collect(Collectors.collectingAndThen(Collectors.joining(", "),
                        result -> !StringUtils.isBlank(result)
                                ? applicationBundle.getString("transshipmentActs") + " - " + result
                                : null));
    }

    private String validateShortageAllocationDates(TransshipmentActDto transshipmentAct) {
        List<UUID> positionIds = transshipmentAct.getPositions()
                .stream()
                .map(TransshipmentActPositionDto::getId)
                .toList();

        InventorySearchCriteria searchCriteria = InventorySearchCriteria.builder()
                .previousActPositionIds(positionIds)
                .dateBefore(transshipmentAct.getDate())
                .build();

        return inventoryService.getDocumentInfo(searchCriteria)
                .stream()
                .map(documentInfoNamingHelper::getName)
                .distinct()
                .collect(Collectors.collectingAndThen(Collectors.joining(", "),
                        result -> !StringUtils.isBlank(result)
                                ? applicationBundle.getString("inventoryActs") + " - " + result
                                : null));
    }

    private <I, T> String buildValidationMessage(TransshipmentActDto transshipmentAct,
                                                 Predicate<TransshipmentActPositionDto> predicate,
                                                 Function<TransshipmentActPositionDto, Identifiable<I>> fieldMapper,
                                                 Function<List<I>, List<T>> fetchFunction,
                                                 Function<T, String> messageMapper,
                                                 String key) {
        List<I> ids = transshipmentAct.getPositions()
                .stream()
                .filter(predicate)
                .map(fieldMapper)
                .filter(Objects::nonNull)
                .map(Identifiable::getId)
                .distinct()
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return null;
        }

        return fetchFunction.apply(ids)
                .stream()
                .map(messageMapper)
                .distinct()
                .collect(Collectors.collectingAndThen(Collectors.joining(", "),
                        result -> !StringUtils.isBlank(result)
                                ? applicationBundle.getString(key) + " - " + result
                                : null));
    }

    private BigDecimal countVolumeDifference(PlanBatchDto planBatch,
                                             TransshipmentActPositionDto position,
                                             List<TransshipmentActPositionDto> positionsWithSamePlanBatch) {
        BigDecimal planBatchVolume = planBatch != null
                ? extractField(planBatch.getAmount(), AmountDto::getValue, BigDecimal.ZERO)
                : BigDecimal.ZERO;

        BigDecimal currentPositionNetVolumeGost = countPositionNetVolumeGost(position);

        if (positionsWithSamePlanBatch == null || positionsWithSamePlanBatch.isEmpty()) {
            return planBatchVolume.subtract(currentPositionNetVolumeGost);
        }

        BigDecimal existingPositionsNetVolumeGost = positionsWithSamePlanBatch
                .stream()
                .map(this::countPositionNetVolumeGost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return planBatchVolume.subtract(currentPositionNetVolumeGost.add(existingPositionsNetVolumeGost));
    }

    private BigDecimal countPositionNetVolumeGost(TransshipmentActPositionDto position) {
        return position.getAdditionalAmounts().stream()
                .filter(am -> TON.equals(extractField(am.getUom(), UomDto::getCode)))
                .map(AmountDto::getValue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    private boolean isPositionShouldBeValidatedByCorrespondingToPbVolume(TransshipmentActPositionDto position) {

        boolean headLossCalculated = position.getPlanBatch() != null && position.getPlanBatch().isHeadLossCalculated();
        val businessOperation = extractField(position.getPlanBatch(), PlanBatchDto::getBusinessOperation);
        val actType = extractField(position.getTransshipmentAct(), TransshipmentActDto::getActType);
        val previousAct = position.getPreviousTransshipmentAct();

        //для партий с ХО 102010, 102020, 102030, 301010, 302010, 302020, 302030
        if (PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION.equals(businessOperation.getPlanBatchType())
                || PlanBatchType.AGENT_OIL.equals(businessOperation.getPlanBatchType())) {

            //для партий с режимом расчета на "голове"
            if (headLossCalculated) {
                // Проверка на соответствие того, что ХО = 102010,
                // Тип документа = Прием на комиссию/Акт приема первого плеча
                if (EXPORT_TRANSPORTABLE_COM_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                        || isAcceptanceActOfFirstShoulder(actType, previousAct))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 102020, Тип документа = Прием на комиссию/Коносамент
                if (EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                        || actType.isBillOfLading(false))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 102030,
                // Тип документа = Прием на комиссию/Акт приема с заполенным предыдщим плечом и условием отгрузки = SEA
                if (EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                        || isAcceptanceActWithPreviousActAndSeaCondition(actType, previousAct))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 301010,
                // Тип документа = Акт приема-сдачи в трубопровод/Акт приема первого плеча
                if (INTERNAL_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (actType.isPipeDispatch() || isAcceptanceActOfFirstShoulder(actType, previousAct))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302010,
                // Тип документа = Акт приема-сдачи в трубопровод/Акт приема первого плеча
                if (EXPORT_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (actType.isPipeDispatch() || isAcceptanceActOfFirstShoulder(actType, previousAct))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302020,
                // Тип документа = Акт приема-сдачи в трубопровод/Коносамент
                if (EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (actType.isPipeDispatch() || actType.isBillOfLading(false))) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302030,
                // Тип документа = Акт приема-сдачи в трубопровод
                // /Акт приема с заполенным предыдщим плечом и условием отгрузки = SEA
                if (EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && (actType.isPipeDispatch()
                        || isAcceptanceActWithPreviousActAndSeaCondition(actType, previousAct))) {
                    return true;
                }

            //для партий с режимом расчета на "хвосте"
            } else {
                // Проверка на соответствие того, что ХО = 102010, Тип документа = Акт приема первого плеча
                if (EXPORT_TRANSPORTABLE_COM_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && isAcceptanceActOfFirstShoulder(actType, previousAct)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 102020, Тип документа = Коносамент
                if (EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO.equals(businessOperation.getCode())
                        && actType.isBillOfLading(false)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 102030,
                // Тип документа = Акт приема с заполенным предыдущим плечом и условием отгрузки = SEA
                if (EXPORT_TRANSPORTABLE_COM_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && isAcceptanceActWithPreviousActAndSeaCondition(actType, previousAct)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 301010, Тип документа = Акт приема первого плеча
                if (INTERNAL_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && isAcceptanceActOfFirstShoulder(actType, previousAct)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302010, Тип документа = Акт приема первого плеча
                if (EXPORT_AGENT_OIL_PIPE_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && isAcceptanceActOfFirstShoulder(actType, previousAct)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302020, Тип документа = Коносамент
                if (EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_NOT_REQUIRED_BO.equals(businessOperation.getCode())
                        && actType.isBillOfLading(false)) {
                    return true;
                }
                // Проверка на соответствие того, что ХО = 302030,
                // Тип документа = Акт приема с заполенным предыдущим плечом и условием отгрузки = SEA
                if (EXPORT_AGENT_OIL_SEA_WITH_DEP_POINT_REQUIRED_BO.equals(businessOperation.getCode())
                        && isAcceptanceActWithPreviousActAndSeaCondition(actType, previousAct)) {
                    return true;
                }
            }
        }

        //для партий с ХО 102040, 102050, 102060
        if (PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION.equals(businessOperation.getPlanBatchType())) {
            // Проверка на соответствие того, что ХО = 102040,
            // Тип документа = Прием на комиссию/Акт приема первого плеча
            if (EXPORT_NOT_TRANSPORTABLE_COM_OIL_PIPE_BO.equals(businessOperation.getCode())
                    && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                    || isAcceptanceActOfFirstShoulder(actType, previousAct))) {
                return true;
            }
            // Проверка на соответствие того, что ХО = 102050,
            // Тип документа = Прием на комиссию/Акт приема первого плеча/Коносамент
            if (EXPORT_NOT_TRANSPORTABLE_COM_OIL_SEA_BO.equals(businessOperation.getCode())
                    && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                    || isAcceptanceActOfFirstShoulder(actType, previousAct)
                    || actType.isBillOfLading(false))) {
                return true;
            }
            // Проверка на соответствие того, что ХО = 102060,
            // Тип документа = Прием на комиссию/Акт приема первого плеча
            if (EXPORT_NOT_TRANSPORTABLE_COM_OIL_RAILWAY_BO.equals(businessOperation.getCode())
                    && (ActionType.COMMISSION_ACCEPTANCE.equals(actType.getActionType())
                    || isAcceptanceActOfFirstShoulder(actType, previousAct))) {
                return true;
            }
        }

        return false;
    }

    private boolean isAcceptanceActOfFirstShoulder(TransshipmentActTypeDto actType, TransshipmentActDto previousAct) {
        return actType.isReceipt() && previousAct == null;
    }

    private boolean isAcceptanceActWithPreviousActAndSeaCondition(TransshipmentActTypeDto actType,
                                                                  TransshipmentActDto previousAct) {
        return actType.isReceipt()
                && previousAct != null
                && actType.isShipmentConditionPresent(SEA);
    }

    private boolean isAnyPositionMatchPredicate(List<TransshipmentActPositionDto> positions,
                                                Predicate<TransshipmentActPositionDto> predicate) {
        return isAnyPositionMatchPredicate(positions, Function.identity(), predicate);
    }

    private <T> boolean isAnyPositionMatchPredicate(List<TransshipmentActPositionDto> positions,
                                                    Function<TransshipmentActPositionDto, T> mapper,
                                                    Predicate<T> predicate) {
        return positions
                .stream()
                .map(mapper)
                .anyMatch(predicate);
    }

    private boolean isAllPositionsMatchPredicate(List<TransshipmentActPositionDto> positions,
                                                 Predicate<TransshipmentActPositionDto> predicate) {
        return isAllPositionsMatchPredicate(positions, Function.identity(), predicate);
    }

    private <T> boolean isAllPositionsMatchPredicate(List<TransshipmentActPositionDto> positions,
                                                     Function<TransshipmentActPositionDto, T> mapper,
                                                     Predicate<T> predicate) {
        return positions
                .stream()
                .map(mapper)
                .allMatch(predicate);
    }

    private boolean isNeedToFillTanker(TransshipmentActDto act) {
        return act.getShipmentCondition().getTransportationType() == TransportationType.WATER
                && (!act.getActType().isReceipt() || hasPositionWithoutPreviousStageData(act))
                && act.getTanker() == null;
    }

    private boolean isNeedToFillVehicleNumber(TransshipmentActDto act) {
        return act.getShipmentCondition().getTransportationType() != TransportationType.WATER
                && !act.getShipmentCondition().isPipe()
                && (!act.getActType().isReceipt() || hasPositionWithoutPreviousStageData(act))
                && StringUtils.isBlank(act.getVehicleNumber());
    }

    private boolean hasPositionWithoutPreviousStageData(TransshipmentActDto act) {
        return act.getPositions().stream()
                .anyMatch(position -> position.getPreviousTransshipmentAct() == null && position.getShipment() == null);
    }

    /**
     * Метод позволяет провалидировать узел операции сохраняемого документа.
     * <br>
     * Проверка успешна в двух случаях:<br>
     *  - Узлы операции сохраняемого акта и предыдущих документов входят в один транспортный хаб<br>
     *  - Если узлы не входят в хаб, то узлы операции предыдущих документов должны быть равны узлу сохраняемого акта.
     * @param act Сохраняемый акт
     * @param activePositions Неудаленные позиции сохраняемого акта
     * @return true, если узел операции соответствует предыдущим документам, иначе false
     */
    private boolean isValidTransshipmentPointInPreviousDocuments(TransshipmentActDto act,
                                                                 List<TransshipmentActPositionDto> activePositions) {
        if (!isNeedToValidateTransshipmentPoint(act, activePositions)) {
            return true;
        }

        Set<UUID> transshipmentPointIds = activePositions.stream()
                .map(TransshipmentActPositionDto::getPreviousTransshipmentAct)
                .filter(Objects::nonNull)
                .map(TransshipmentActDto::getTransshipmentPoint)
                .map(RouteNodeDto::getId)
                .collect(Collectors.toSet());

        transshipmentPointIds.add(act.getTransshipmentPoint().getId());

        // Если в коллекции 1 ID, то это значит, что узлы операции предыдущих документов равны узлу сохраняемого акта.
        if (transshipmentPointIds.size() == 1) {
            return true;
        }

        return transportHubService.findTransportRouteNodes(transshipmentPointIds).size() == 1;
    }

    private boolean isNeedToValidateTransshipmentPoint(TransshipmentActDto act,
                                                       List<TransshipmentActPositionDto> activePositions) {
        if (!act.getActType().isDispatch()) {
            return false;
        }

        return activePositions.stream()
                .anyMatch(pos -> pos.getPreviousTransshipmentAct() != null);
    }

    private boolean isDestinationPointMissing(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getActType().isDispatch()
                && !transshipmentAct.getActType().isOutside()
                && !transshipmentAct.getShipmentCondition().isPipe()
                && transshipmentAct.getDestinationPoint() == null
                && transshipmentAct.getCargoType() == CargoType.OIL_PRODUCT;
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
