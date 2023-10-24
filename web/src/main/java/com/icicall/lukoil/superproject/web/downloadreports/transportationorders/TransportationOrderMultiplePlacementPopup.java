package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementHolder;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementProcessor;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderMultiplePlacementPopup implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderPlacementService orderPlacementService;
    final TransportationOrderPlacementQuery orderPlacementQuery;
    final TransportationOrderPlacementExcelExporter orderPlacementExporter;
    final TransportationOrderPlacementProcessor placementProcessor;
    final ResourceBundle transportationOrderPlacementBundle;
    final ResourceBundle messagesBundle;
    final ConsigneeNamingHelper consigneeNamingHelper;

    String currentUserId;
    String currentUsername;

    @Getter
    @Setter
    CargoType cargoType;

    @Getter
    @Setter
    YearMonth shippingPeriod;

    @Getter
    TransportationOrderOperationType operationType;

    @Getter
    List<PlanBatchOrderPlacementDto> items = new ArrayList<>();

    TransportationOrderPlacementHolder orderPlacementHolder;

    public boolean prepareToCreate(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CREATION;

        prepareFilters(filters);
        prepareItems();

        return true;
    }

    public boolean prepareToCorrect(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CORRECTION;

        prepareFilters(filters);
        prepareItems();

        return true;
    }

    private void prepareItems() {
        var planBatches = orderPlacementQuery.perform(toSearchCriteria())
                .stream()
                .sorted(Comparator.comparing(PlanBatchOrderPlacementDto::getId, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        items.clear();
        items.addAll(planBatches);
    }

    public void update() {
        prepareItems();
    }

    public void placeOrders() {
        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();
        if (CollectionUtils.isEmpty(selectedPlanBatches)) {
            Toasts.showError(messagesBundle.getString("needChooseAtLeastOnePlanBatch"));
            return;
        }

        if (isPresentInconsistentField(selectedPlanBatches)) {
            Toasts.showError(messagesBundle.getString("selectedPlanBatchesAreInDifferentGroups"));
            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());

        var placementConfig = placementProcessor.getPlacementConfig(
                currentUserId, TransportationOrderType.MULTIPLE, operationType, transportationOrderPlacementBundle);

        var placedOrders = orderPlacementService.placeOrders(planBatches, placementConfig);

        orderPlacementHolder = placementProcessor.prepareToDownloadTransportationOrders(placedOrders,
                placementConfig,
                consigneeNamingHelper);

        clickHiddenDownloadButton();

        closePopup();
    }

    private boolean isPresentInconsistentField(List<PlanBatchOrderPlacementDto> planBatches) {
        return planBatches.stream()
                .map(PlanBatchOrderPlacementDto::getGroupKey)
                .distinct()
                .count() > 1;
    }

    private PlanBatchSearchCriteria buildSearchCriteria() {
        var ids = getSelectedPlanBatches()
                .stream()
                .map(PlanBatchOrderPlacementDto::getId)
                .collect(Collectors.toList());

        return PlanBatchSearchCriteria
                .builder()
                .ids(ids)
                .username(currentUsername)
                .build();
    }

    private void clickHiddenDownloadButton() {
        if (!FacesContext.getCurrentInstance().isValidationFailed()) {
            String clickDownloadButtonScript =
                    "document.getElementById('hiddenDownloadMultiplePlacementOrder').click()";
            Ajax.oncomplete(clickDownloadButtonScript);

            Ajax.oncomplete("updatePlanBatches()");
        }
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        orderPlacementExporter.downloadReport(orderPlacementHolder);
    }

    private void prepareFilters(PlanBatchesManager.Filters filters) {
        this.currentUserId = filters.getUserId();
        this.currentUsername = filters.getUserName();
        this.cargoType = filters.getCargoType();
        this.shippingPeriod = filters.getShippingPeriod();
    }

    private List<PlanBatchOrderPlacementDto> getSelectedPlanBatches() {
        return items.stream()
                .filter(PlanBatchOrderPlacementDto::isSelected)
                .collect(Collectors.toList());
    }

    private void closePopup() {
        Ajax.oncomplete(
                "M.Modal.getInstance(document.getElementById('transportationOrderMultiplePlacementPopup')).close();"
        );
    }

    public String getTitleBundle() {
        return operationType == TransportationOrderOperationType.CREATION
                ? "selectTransportationOrdersToCreateOrders"
                : "selectTransportationOrdersToCorrectOrders";
    }

    private OrderPlacementSearchCriteria toSearchCriteria() {
        return OrderPlacementSearchCriteria.builder()
                .username(currentUsername)
                .shippingPeriod(shippingPeriod)
                .operationType(operationType)
                .build();
    }

    public String getOutgoingNumberDescription(PlanBatchOrderPlacementDto planBatchOrderPlacement) {
        TransportationOrderDto lastUnloadedOrder = planBatchOrderPlacement.getLastUnloadedOrder();
        if (lastUnloadedOrder == null || lastUnloadedOrder.getOutgoingNumber() == null) {
            return null;
        }

        return String.format("%s-%s-%s",
                transportationOrderPlacementBundle.getString("oilProductOutgoingNumber"),
                DateUtils.getDateFormatter(DateUtils.DatePattern.MM).format(lastUnloadedOrder.getOutgoingNumberDate()),
                lastUnloadedOrder.getOutgoingNumber());
    }

    public boolean isConfirmationPopupDisabled() {
        if (operationType == TransportationOrderOperationType.CORRECTION) {
            return true;
        }

        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();

        return selectedPlanBatches.isEmpty()
                || isPresentInconsistentField(selectedPlanBatches)
                || selectedPlanBatches.stream()
                .map(PlanBatchOrderPlacementDto::getGroupKey)
                .findAny()
                .stream()
                .flatMap(group -> items.stream()
                        .filter(item -> item.getGroupKey().equals(group)))
                .noneMatch(PlanBatchOrderPlacementDto::isDraft);
    }
}
