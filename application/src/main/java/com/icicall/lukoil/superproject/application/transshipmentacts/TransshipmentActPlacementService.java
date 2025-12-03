package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.application.utils.Constants.INTEGRATION_DELAY_STEP;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.text.MessageFormat.format;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPlacementService {
    PlanBatchService planBatchService;
    TransshipmentActs transshipmentActs;
    UomService uomService;
    TransshipmentActService transshipmentActService;
    TransshipmentActTypeService transshipmentActTypeService;
    ShipmentConditionService shipmentConditionService;

    //TODO: refactor with using entities as common
    public TransshipmentActPlacementResult createAgentTransshipmentActs(@NonNull List<Integer> planBatchIds,
                                                                        @NonNull ResourceBundle messagesBundle,
                                                                        @NonNull String username,
                                                                        @NonNull String userCompanyId) {
        PlanBatchSearchCriteria planBatchSearchCriteria = PlanBatchSearchCriteria.builder()
                .ids(planBatchIds)
                .username(username)
                .restricted(true)
                .build();
        Collection<PlanBatchDto> selectedPlanBatches = planBatchService.getAll(planBatchSearchCriteria);
        TransshipmentActPlacementResult.Builder result = TransshipmentActPlacementResult.builder();

        List<Integer> planBatchWithActIds = selectedPlanBatches.stream()
                .filter(this::transshipmentAgentActExists)
                .map(PlanBatchDto::getId)
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(planBatchWithActIds)) {
            String ids = StringUtils.join(", ", planBatchWithActIds);
            result.addInfo(format(messagesBundle.getString("transhipmentActsForPlanBatchesAlreadyExist"), ids));
        }

        List<Integer> planBatchWithoutRouteTelegramIds = selectedPlanBatches.stream()
                .filter(p -> p.getShippingDocument() == null
                        || StringUtils.isBlank(p.getShippingDocument().getRouteTelegramNumber()))
                .map(PlanBatchDto::getId)
                .filter(id -> !planBatchWithActIds.contains(id))
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(planBatchWithoutRouteTelegramIds)) {
            String ids = StringUtils.join(", ", planBatchWithoutRouteTelegramIds);
            result.addInfo(format(messagesBundle.getString("noRouteTelegramForPlanBatches"), ids));
        }

        ShipmentConditionDto shipmentCondition = shipmentConditionService.getByCode(PIPE);

        TransshipmentActTypeSearchCriteria searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.DISPATCH)
                .shipmentConditionId(shipmentCondition.getId())
                .build();

        TransshipmentActTypeDto shipmentActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No act type found with action type "
                        + ActionType.DISPATCH + " and shipment condition " + PIPE));

        searchCriteria = TransshipmentActTypeSearchCriteria.builder()
                .actionType(ActionType.RECEIPT)
                .shipmentConditionId(shipmentCondition.getId())
                .build();

        TransshipmentActTypeDto acceptanceActType = transshipmentActTypeService.getAll(searchCriteria)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No act type found with action type "
                        + ActionType.RECEIPT + " and shipment condition " + PIPE));

        List<PlanBatchDto> planBatchesForActsSaving = selectedPlanBatches.stream()
                .filter(p -> !planBatchWithActIds.contains(p.getId())
                        && !planBatchWithoutRouteTelegramIds.contains(p.getId()))
                .collect(Collectors.toUnmodifiableList());

        UomDto uom = uomService.getByCode(KsssCodeConstants.Uom.TON);

        List<Integer> planBatchesWithSavedActsIds = planBatchesForActsSaving.stream()
                .filter(p -> createAgentActs(p,
                        shipmentActType,
                        acceptanceActType,
                        shipmentCondition,
                        uom,
                        userCompanyId)
                        .isSuccess())
                .map(PlanBatchDto::getId)
                .collect(Collectors.toList());

        List<Integer> planBatchesWithErrorIds = planBatchesForActsSaving.stream()
                .map(PlanBatchDto::getId)
                .filter(id -> !planBatchesWithSavedActsIds.contains(id))
                .collect(Collectors.toUnmodifiableList());

        if (!CollectionUtils.isEmpty(planBatchesWithSavedActsIds)) {
            String ids = StringUtils.join(", ", planBatchesWithSavedActsIds);
            result.addInfo(format(messagesBundle.getString("transhipmentActsForPlanBatchesCreated"), ids));
        }

        if (!CollectionUtils.isEmpty(planBatchesWithErrorIds)) {
            String ids = StringUtils.join(", ", planBatchesWithErrorIds);
            result.addError(
                    format(messagesBundle.getString("transhipmentActsForPlanBatchesCreatedWithError"), ids));
        }

        return result.build();
    }

    private boolean transshipmentAgentActExists(@NonNull PlanBatchDto planBatch) {
        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .planBatchId(planBatch.getId())
                .onlyActive(true)
                .actionTypes(List.of(ActionType.RECEIPT, ActionType.DISPATCH))
                .build();

        return transshipmentActs.isExists(searchCriteria);
    }

    private RequestResult<TransshipmentActDto> createAgentActs(@NonNull PlanBatchDto planBatch,
                                                               @NonNull TransshipmentActTypeDto shipmentActType,
                                                               @NonNull TransshipmentActTypeDto acceptanceActType,
                                                               @NonNull ShipmentConditionDto shipmentCondition,
                                                               @NonNull UomDto uom,
                                                               @NonNull String userCompanyId) {

        BigDecimal quantityIn = extractField(planBatch.getShippingDocument(),
                ShippingDocumentDto::getQuantityIn);

        BigDecimal quantityOut = extractField(planBatch.getShippingDocument(),
                ShippingDocumentDto::getQuantityOut);

        if (quantityIn == null || quantityOut == null) {
            return RequestResult.buildFailureRequestResult("Empty transportation order volumes");
        }

        TransshipmentActDto shipmentAct = buildAgentTransshipmentAct(planBatch,
                shipmentActType,
                planBatch.getMaterial(),
                shipmentCondition,
                planBatch.getDeparturePoint(),
                planBatch.getDestinationPoint(),
                null,
                uom,
                quantityIn);

        RequestResult<TransshipmentActDto> result =
                transshipmentActService.save(shipmentAct, ExecutionContext.of(userCompanyId));
        if (result.isFailure()) {
            return result;
        }

        TransshipmentActDto acceptanceAct = buildAgentTransshipmentAct(planBatch,
                acceptanceActType,
                planBatch.getMaterial(),
                shipmentCondition,
                planBatch.getDestinationPoint(),
                planBatch.getDestinationPoint(),
                shipmentAct,
                uom,
                quantityOut);

        return transshipmentActService.save(acceptanceAct,
                ExecutionContext.of(userCompanyId, Duration.ofMinutes(INTEGRATION_DELAY_STEP)));
    }

    private TransshipmentActDto buildAgentTransshipmentAct(@NonNull PlanBatchDto planBatch,
                                                           @NonNull TransshipmentActTypeDto actType,
                                                           @NonNull MaterialTechnicalResourceNodeDto material,
                                                           @NonNull ShipmentConditionDto shipmentCondition,
                                                           @NonNull RouteNodeDto transshipmentPoint,
                                                           RouteNodeDto destinationPoint,
                                                           TransshipmentActDto previousTransshipmentAct,
                                                           @NonNull UomDto uom,
                                                           @NonNull BigDecimal volume) {

        String routeTelegramNumber = extractField(planBatch.getShippingDocument(),
                ShippingDocumentDto::getRouteTelegramNumber,
                "");

        String numberTemplate = actType.isReceipt()
                ? "R/%s"
                : "D/%s";

        AmountDto amount = AmountDto.builder()
                .value(volume)
                .uom(uom)
                .build();

        List<AmountDto> additionalAmounts = new ArrayList<>();

        if (KsssCodeConstants.Uom.TON.equals(uom.getCode())) {
            additionalAmounts.add(amount);
        }

        TransshipmentActDto transshipmentAct = TransshipmentActDto.builder()
                .actType(actType)
                .cargoType(CargoType.OIL)
                .date(planBatch.getShippingPeriod().atEndOfMonth())
                .number(String.format(numberTemplate, routeTelegramNumber))
                .material(material)
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .approvalStatus(ApprovalStatus.APPROVED)
                .approvalStatusTimestamp(Instant.now())
                .amount(amount)
                .additionalAmounts(additionalAmounts)
                .build();

        TransshipmentActPositionDto position = TransshipmentActPositionDto.builder()
                .transshipmentAct(transshipmentAct)
                .planBatch(planBatch)
                .previousTransshipmentAct(previousTransshipmentAct)
                .amount(amount)
                .additionalAmounts(additionalAmounts)
                .build();

        transshipmentAct.getPositions().add(position);

        return transshipmentAct;
    }
}
