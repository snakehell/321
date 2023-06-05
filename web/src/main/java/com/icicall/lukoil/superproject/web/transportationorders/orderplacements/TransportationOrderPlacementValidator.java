package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.UnloadType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPlacementValidator implements Serializable {

    final ResourceBundle messagesBundle;

    public String validateEqualityFields(List<PlanBatchOrderPlacementDto> planBatches) {
        var withInconsistentFields = getIdsWithInconsistentFields(planBatches);

        if (StringUtils.hasText(withInconsistentFields)) {
            return String.format(
                    messagesBundle.getString("selectedPlanBatchesHaveDifferentFields"), withInconsistentFields);
        }

        return null;
    }

    public boolean canBeCreated(PlanBatchOrderPlacementDto orderPlacementDto) {
        var lastPlacedOrder = orderPlacementDto.getLastUnloadedOrder();

        if (lastPlacedOrder != null) {
            return false;
        }

        return commonValidation(orderPlacementDto);
    }

    public boolean canBeCreated(PlanBatchReportDto planBatchReport) {
        return canBeCreated(convertToOrderPlacementDto(planBatchReport));
    }

    public boolean canBeCorrected(PlanBatchOrderPlacementDto orderPlacementDto, UnloadType unloadType) {
        var lastPlacedOrder = orderPlacementDto.getLastUnloadedOrder();

        if (lastPlacedOrder == null) {
            return false;
        }

        var commonValidation = commonValidation(orderPlacementDto);

        return commonValidation && unloadType.equals(lastPlacedOrder.getUnloadType());
    }

    public boolean canBeCorrected(PlanBatchReportDto planBatchReport) {
        return canBeCorrected(convertToOrderPlacementDto(planBatchReport), UnloadType.SINGLE);
    }

    private boolean commonValidation(PlanBatchOrderPlacementDto orderPlacementDto) {
        List<PlanBatchType> validTypes = List.of(
                PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION,
                PlanBatchType.AGENT_OIL,
                PlanBatchType.OIL_PRODUCTS
        );

        var approvalStatus = orderPlacementDto.getApprovalStatus();
        if (approvalStatus == null || approvalStatus.equals(ApprovalStatus.DRAFT)) {
            return false;
        }

        return validTypes.contains(orderPlacementDto.getPlanBatchType());
    }

    private PlanBatchOrderPlacementDto convertToOrderPlacementDto(PlanBatchReportDto planBatch) {
        return PlanBatchOrderPlacementDto.builder()
                .planBatchType(planBatch.getPlanBatchType())
                .approvalStatus(planBatch.getApprovalStatus())
                .lastUnloadedOrder(planBatch.getLastUnloadedOrder())
                .build();
    }

    private String getIdsWithInconsistentFields(List<PlanBatchOrderPlacementDto> planBatches) {
        var planBatch = planBatches.get(0);

        Predicate<PlanBatchOrderPlacementDto> equalityFields = pb -> !pb.getConsignor().equals(planBatch.getConsignor())
                || !pb.getTariffPayer().equals(planBatch.getTariffPayer())
                || pb.isHeadLossCalculated() != planBatch.isHeadLossCalculated();

        return planBatches.stream()
                .filter(pb -> !pb.equals(planBatch))
                .filter(equalityFields)
                .map(PlanBatchOrderPlacementDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }
}
