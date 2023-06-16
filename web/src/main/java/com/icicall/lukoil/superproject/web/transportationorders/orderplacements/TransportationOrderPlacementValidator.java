package com.icicall.lukoil.superproject.web.transportationorders.orderplacements;

import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderPlacementValidator implements Serializable {

    final ResourceBundle messagesBundle;

    public String validateEqualityFields(List<PlanBatchOrderPlacementDto> planBatches) {
        if (isPresentInconsistentField(planBatches)) {
            return messagesBundle.getString("selectedPlanBatchesAreInDifferentGroups");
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

    public boolean canBeCorrected(PlanBatchOrderPlacementDto orderPlacementDto,
                                  TransportationOrderType transportationOrderType) {
        var lastPlacedOrder = orderPlacementDto.getLastUnloadedOrder();

        if (lastPlacedOrder == null) {
            return false;
        }

        var commonValidation = commonValidation(orderPlacementDto);

        return commonValidation && transportationOrderType.equals(lastPlacedOrder.getTransportationOrderType());
    }

    public boolean canBeCorrected(PlanBatchReportDto planBatchReport) {
        return canBeCorrected(convertToOrderPlacementDto(planBatchReport), TransportationOrderType.SINGLE);
    }

    private boolean commonValidation(PlanBatchOrderPlacementDto orderPlacementDto) {
        List<PlanBatchType> validTypes = List.of(
                PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION,
                PlanBatchType.AGENT_OIL,
                PlanBatchType.OIL_PRODUCTS
        );

        var approvalStatus = orderPlacementDto.getApprovalStatus();

        if (!ApprovalStatus.APPROVED.equals(approvalStatus)) {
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

    private boolean isPresentInconsistentField(List<PlanBatchOrderPlacementDto> planBatches) {
        var groupedByKey = planBatches.stream()
                .collect(Collectors.groupingBy(PlanBatchOrderPlacementDto::getGroupKey));

        return groupedByKey.entrySet().size() > 1;
    }
}
