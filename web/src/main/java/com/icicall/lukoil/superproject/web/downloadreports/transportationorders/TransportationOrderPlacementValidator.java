package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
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

    public String validateOrderCreationRequest(List<PlanBatchDto> planBatches) {
        var statusHolder = new TransportationOrderPlacementValidatorStatus();

        var withTransportationOrder = getIdsWithTransportationOrder(planBatches);

        if (planBatches.size() > 1) {

            if (StringUtils.hasText(withTransportationOrder)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesAlreadyHaveOrders"), withTransportationOrder));
            }

            var withExportMarket = getIdsWithExportMarket(planBatches);

            if (StringUtils.hasText(withExportMarket)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveExportMarket"), withExportMarket));
            }

            var withIncorrectCargoType = getIdsWithIncorrectCargoType(planBatches);

            if (StringUtils.hasText(withIncorrectCargoType)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesAreNotOilProduct"), withIncorrectCargoType));
            }

            var withInconsistentFields = getIdsWithInconsistentFields(planBatches);

            if (StringUtils.hasText(withInconsistentFields)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveDifferentFields"), withInconsistentFields));
            }

            return statusHolder.convertToErrorMessage();
        }

        if (StringUtils.hasText(withTransportationOrder)) {
            statusHolder.addErrorMessage(String.format(
                    messagesBundle.getString("selectedPlanBatchesAlreadyHaveOrders"), withTransportationOrder));
        }

        return statusHolder.convertToErrorMessage();
    }

    public String validateOrderCorrectionRequest(List<PlanBatchDto> planBatches) {
        var statusHolder = new TransportationOrderPlacementValidatorStatus();

        var withoutTransportationOrder = getIdsWithoutTransportationOrder(planBatches);

        if (planBatches.size() > 1) {
            if (StringUtils.hasText(withoutTransportationOrder)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesDoNotHaveOrders"), withoutTransportationOrder));
            }

            var withExportMarket = getIdsWithExportMarket(planBatches);

            if (StringUtils.hasText(withExportMarket)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveExportMarket"), withExportMarket));
            }

            var withIncorrectCargoType = getIdsWithIncorrectCargoType(planBatches);

            if (StringUtils.hasText(withIncorrectCargoType)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesAreNotOilProduct"), withIncorrectCargoType));
            }

            var withInconsistentFields = getIdsWithInconsistentFields(planBatches);

            if (StringUtils.hasText(withInconsistentFields)) {
                statusHolder.addErrorMessage(String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveDifferentFields"), withInconsistentFields));
            }

            return statusHolder.convertToErrorMessage();
        }

        if (StringUtils.hasText(withoutTransportationOrder)) {
            statusHolder.addErrorMessage(String.format(
                    messagesBundle.getString("selectedPlanBatchDoesNotHasOrder"), withoutTransportationOrder));
        }

        return statusHolder.convertToErrorMessage();
    }

    private String getIdsWithoutTransportationOrder(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .filter(pb -> pb.getTransportationOrder() == null)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private String getIdsWithTransportationOrder(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .filter(pb -> pb.getTransportationOrder() != null)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private String getIdsWithExportMarket(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .filter(pb -> pb.getMarket() == Market.EXPORT)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private String getIdsWithIncorrectCargoType(List<PlanBatchDto> planBatches) {
        return planBatches.stream()
                .filter(pb -> pb.getCargoType() != CargoType.OIL_PRODUCT)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private String getIdsWithInconsistentFields(List<PlanBatchDto> planBatches) {
        var planBatch = planBatches.get(0);

        Predicate<PlanBatchDto> equalityFields = pb -> !pb.getConsignee().equals(planBatch.getConsignee())
                || !pb.getTransportationTariffPayer().equals(planBatch.getTransportationTariffPayer())
                || pb.isHeadLossCalculated() != planBatch.isHeadLossCalculated();

        return planBatches.stream()
                .filter(pb -> !pb.equals(planBatch))
                .filter(equalityFields)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private static class TransportationOrderPlacementValidatorStatus {
        List<String> errorMessages = new ArrayList<>();

        void addErrorMessage(String errorMessage) {
            this.errorMessages.add(errorMessage);
        }

        String convertToErrorMessage() {
            return String.join("\n", errorMessages);
        }
    }
}
