package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.MultipleTransportationOrderHasSameMonthRequestNumberQuery;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementGroupRow;
import com.icicall.lukoil.superproject.web.externalencodingdictionaries.TransportationOrderHelper;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementHolder;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementProcessor;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderMultiplePlacementPopup implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderPlacementService orderPlacementService;
    final TransportationOrderPlacementQuery orderPlacementQuery;
    final MultipleTransportationOrderHasSameMonthRequestNumberQuery transportationOrderHasSameMonthRequestNumberQuery;
    final TransportationOrderPlacementExcelExporter orderPlacementExporter;
    final TransportationOrderPlacementProcessor placementProcessor;
    final ResourceBundle transportationOrderPlacementBundle;
    final ResourceBundle messagesBundle;
    final ConsigneeNamingHelper consigneeNamingHelper;
    final TransportationOrderHelper transportationOrderHelper;
    final ExternalEncodingDictionaryService externalEncodingDictionaryService;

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

    public boolean prepare(PlanBatchesManager.Filters filters,
                           TransportationOrderDto order,
                           Integer planBatchId) {
        if (order == null) {
            prepareToCreate(filters);
        } else {
            prepareToCorrect(filters);
        }

        checkSelectedItemFromGeneralTable(planBatchId);

        return true;
    }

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
        Predicate<PlanBatchOrderPlacementDto> modifyDeterminerFilter =
                operationType == TransportationOrderOperationType.CORRECTION
                        ? PlanBatchOrderPlacementDto::isModified
                        : planBatch -> true;

        var planBatches = orderPlacementQuery.perform(toSearchCriteria())
                .stream()
                .filter(modifyDeterminerFilter)
                .sorted(Comparator.comparing(PlanBatchOrderPlacementDto::getId, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        planBatches.stream()
                .collect(Collectors.groupingBy(PlanBatchOrderPlacementDto::getGroupKey))
                .forEach((key, value) -> value.forEach(planBatch -> planBatch.setGroupKey(key)));

        items.clear();
        items.addAll(planBatches);
    }

    private void checkSelectedItemFromGeneralTable(Integer planBatchId) {
        items.stream()
                .filter(item -> item.getId().equals(planBatchId))
                .findFirst()
                .ifPresent(item -> {
                    item.setSelected(true);
                    onGroupItemSelected(item.getGroupKey());
                });
    }

    public void update() {
        prepareItems();
    }

    public void placeOrders() {
        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            Toasts.showError(validationMessage);
            processOncompleteToRemoveDisabledButtonAttribute();

            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());

        var placementConfig = getPlacementConfig(operationType);

        var placedOrders = orderPlacementService.placeOrders(planBatches, placementConfig);

        val matches = getTransportationOrdersDescriptions(planBatches);

        transportationOrderHelper.displayMatchesWarningMessages(matches, planBatches);

        orderPlacementHolder = placementProcessor.prepareToDownloadTransportationOrders(
                placedOrders,
                placementConfig,
                consigneeNamingHelper,
                new ExternalDescriptionsMatchingHelper(matches));

        clickHiddenDownloadButton();

        closePopup();
    }

    private void processOncompleteToRemoveDisabledButtonAttribute() {
        String disabledBlock = "document.getElementById("
                + "'transportationOrderMultiplePlacementPopup"
                + ":transportationOrderMultiplePlacementPopupForm"
                + ":unloadTransportationOrders').attr('disabled', 'false')";
        Ajax.oncomplete(disabledBlock);
    }

    private Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>>
            getTransportationOrdersDescriptions(List<PlanBatchDto> planBatches) {

        Map<String, List<ExternalEncodingDictionaryDto>> materials = new HashMap<>();

        Map<ExternalEncodingDictionaryDocumentType,
                Map<String, List<ExternalEncodingDictionaryDto>>> result = new HashMap<>();

        if (!planBatches.isEmpty() && planBatches.get(0).getCargoType() == CargoType.OIL_PRODUCT) {
            materials = getDescriptions(planBatches, ExternalEncodingDictionaryDocumentType.PRODUCT);
            result.put(ExternalEncodingDictionaryDocumentType.PRODUCT, materials);
        }

        val consignee = getDescriptions(
                planBatches, ExternalEncodingDictionaryDocumentType.COUNTERPARTY);

        result.put(ExternalEncodingDictionaryDocumentType.COUNTERPARTY, consignee);

        val routeNodes = getDescriptions(
                planBatches, ExternalEncodingDictionaryDocumentType.ROUTE_NODE);

        result.put(ExternalEncodingDictionaryDocumentType.ROUTE_NODE, routeNodes);

        return result;
    }

    private Map<String, List<ExternalEncodingDictionaryDto>> getDescriptions(
            List<PlanBatchDto> planBatches, ExternalEncodingDictionaryDocumentType type) {
        ExternalEncodingDictionarySearchCriteria searchCriteria =
                transportationOrderHelper.getSearchCriteria(planBatches, type);

        if (searchCriteria == null) {
            return Collections.emptyMap();
        }

        return externalEncodingDictionaryService.getGroupedByDictionaryCodes(searchCriteria);
    }

    public void unloadMultipleTransportationOrdersAsDraft() {
        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            Toasts.showError(validationMessage);
            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());

        var placementConfig = getPlacementConfig(operationType);

        var draftOrders = planBatches.stream()
                .map(planBatch -> orderPlacementService.buildDraftTransportationOrder(
                        planBatch, getLastOrderFromSelectedPlanBatches(planBatch.getId()), placementConfig))
                .collect(Collectors.toList());

        val matches = getTransportationOrdersDescriptions(planBatches);

        transportationOrderHelper.displayMatchesWarningMessages(matches, planBatches);

        orderPlacementHolder = placementProcessor.prepareToDownloadTransportationOrders(
                draftOrders,
                placementConfig,
                consigneeNamingHelper,
                true,
                new ExternalDescriptionsMatchingHelper(matches));

        clickHiddenDownloadButton();
    }

    private String getValidationMessage() {
        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();
        if (CollectionUtils.isEmpty(selectedPlanBatches)) {
            return messagesBundle.getString("needChooseAtLeastOnePlanBatch");
        }

        if (isPresentInconsistentField(selectedPlanBatches)) {
            return messagesBundle.getString("selectedPlanBatchesAreInDifferentGroups");
        }

        if (operationType == TransportationOrderOperationType.CORRECTION) {
            var differentMonthlyRequestNumbers = selectedPlanBatches.stream()
                    .limit(1)
                    .map(PlanBatchOrderPlacementDto::getLastUnloadedOrder)
                    .noneMatch(lastOrder -> transportationOrderHasSameMonthRequestNumberQuery.perform(
                            lastOrder.getOutgoingNumber(), lastOrder.getNumber()));

            if (differentMonthlyRequestNumbers) {
                return messagesBundle.getString("allPlanBatchesFromFirstMultipleOrderMustHaveSameMonthRequestNumber");
            }
        }

        return null;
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
            String clickDownloadButtonScript = "document.getElementById("
                    + "'transportationOrderMultiplePlacementPopup"
                    + ":transportationOrderMultiplePlacementPopupForm"
                    + ":hiddenDownloadMultiplePlacementOrder').click()";
            Ajax.oncomplete(clickDownloadButtonScript);

            Ajax.oncomplete("updatePlanBatches()");
        }
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        orderPlacementExporter.downloadReport(orderPlacementHolder);
    }

    private TransportationOrderDto getLastOrderFromSelectedPlanBatches(Integer planBatchId) {
        return getSelectedPlanBatches()
                .stream()
                .filter(selectedItem -> selectedItem.getId().equals(planBatchId))
                .map(PlanBatchOrderPlacementDto::getLastUnloadedOrder)
                .filter(Objects::nonNull)
                .findAny()
                .orElse(null);
    }

    private void prepareFilters(PlanBatchesManager.Filters filters) {
        this.currentUserId = filters.getUserId();
        this.currentUsername = filters.getUserName();
        this.cargoType = filters.getCargoTypes().get(0);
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

    private TransportationOrderPlacementConfig getPlacementConfig(TransportationOrderOperationType operationType) {
        return placementProcessor.getPlacementConfig(
                currentUserId, TransportationOrderType.MULTIPLE, operationType, transportationOrderPlacementBundle);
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
                DateUtils.getDateFormatter(DateUtils.DatePattern.MM).format(lastUnloadedOrder.getShippingPeriod()),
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

    public void onGroupItemSelected(PlanBatchOrderPlacementGroupRow groupRow) {
        var allItemsSelected = filteredItemsByGroup(groupRow).allMatch(PlanBatchOrderPlacementDto::isSelected);

        if (allItemsSelected || groupRow.isCheckedGroup()) {
            groupRow.setCheckedGroup(!groupRow.isCheckedGroup());
        }
    }

    public void onGroupSelected(PlanBatchOrderPlacementGroupRow groupRow) {
        filteredItemsByGroup(groupRow).forEach(item -> item.setSelected(groupRow.isCheckedGroup()));
    }

    private Stream<PlanBatchOrderPlacementDto> filteredItemsByGroup(PlanBatchOrderPlacementGroupRow groupRow) {
        return items.stream()
                .filter(item -> item.getReadinessStatus() == ReadinessStatus.COMPLETE)
                .filter(item -> item.getGroupKey().equals(groupRow));
    }
}
