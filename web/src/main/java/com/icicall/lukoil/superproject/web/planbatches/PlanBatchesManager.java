package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts.FreightCostService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPlacementResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPlacementService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoTypeClassification;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSoldInfo;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.web.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.web.converters.filterconverters.BusinessOperationsFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SalesPlacesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ShipmentConditionFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.SubsoilTractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.planbatches.PlanBatchExcelExporter;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.utils.TransportationOrderNamingHelper;
import com.icicall.lukoil.superproject.web.validators.PeriodValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.EXTENDED_PERIOD_LIMIT;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final PlanBatchCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;
    final ResourceBundle applicationBundle;
    final ShippingDocumentIntegrationService shippingDocumentIntegrationService;
    final FreightCostService freightCostService;
    final BusinessOperations businessOperationsKeeper;
    final DataTableContextSorter dataTableContextSorter;
    final CounterpartyService counterpartyService;
    final TransshipmentActPlacementService transshipmentActPlacementService;
    final PlanBatchExcelExporter excelExporter;
    final AvailableCargoTypes availableCargoTypes;
    final LocaleController localeController;
    final TransportationOrderNamingHelper transportationOrderNamingHelper;

    @Getter
    final Filters filters;

    @Getter
    List<PlanBatchReportDto> items = Collections.emptyList();

    @Getter
    PlanBatchSoldInfo soldInfo;

    @Getter
    @Setter
    boolean allSelected;

    @Getter
    List<CounterpartyDto> resourceOwners = Collections.emptyList();

    List<PlanBatchPrintedForm> report = Collections.emptyList();

    @Getter
    List<TransferStatus> actualTransferStatuses = Collections.emptyList();

    @Getter
    PlanBatchSummaryInfo totalInfo = new PlanBatchSummaryInfo();

    @Getter
    PlanBatchSummaryInfo selectedInfo = new PlanBatchSummaryInfo(PlanBatchReportDto::isSelected);

    @Setter
    PlanBatchReportDto selectedItem;

    boolean viewIsCreated = false;

    @PostConstruct
    private void init() {
        resourceOwners = counterpartyService.getAll(CounterpartySearchCriteria.builder()
                .role(Role.RESOURCE_OWNER)
                .build());

        if (filters.isCargoTypeFilled() && StringUtils.isBlank(filters.getPeriodValidationMessage())) {
            items = planBatchService.getReports(filters.toSearchCriteria());
            fillSoldInfo();
            fillLabelsForTransportationOrders();
            sortItems();

            totalInfo.recalculate(items);
            selectedInfo.reset();
        }

        actualTransferStatuses = TransferStatus.getActualTransferStatuses();
        viewIsCreated = true;
    }

    public List<BusinessOperationDto> getBusinessOperations() {
        return businessOperationsKeeper.getAllValues();
    }

    public void update() {
        selectedItem = null;
        String validateMessage = filters.validateFilters();

        if (!StringUtils.isBlank(validateMessage)) {
            ToastAssistant.showError(validateMessage);
            return;
        }

        allSelected = false;
        items = planBatchService.getReports(filters.toSearchCriteria());
        fillSoldInfo();
        fillLabelsForTransportationOrders();
        sortItems();
        totalInfo.recalculate(items);
        selectedInfo.reset();
        filters.save();
    }

    public void sortItems() {
        final Consumer<List<PlanBatchReportDto>> sorter = this::sortItems;

        dataTableContextSorter.sort(DataTablePath.PLAN_BATCHES.getDataTableId(), sorter, items, viewIsCreated);
    }

    private void sortItems(List<PlanBatchReportDto> list) {
        list.sort(Comparator.comparing(PlanBatchReportDto::getId, nullsLast(reverseOrder())));
    }

    public void onAllSelected() {
        items.stream()
                .filter(PlanBatchReportDto::isCompleteDocument)
                .forEach(i -> i.setSelected(allSelected));

        selectedInfo.recalculate(items);
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .filter(PlanBatchReportDto::isCompleteDocument)
                .allMatch(PlanBatchReportDto::isSelected);

        selectedInfo.recalculate(items);
    }

    private void fillSoldInfo() {
        if (!isCargoTypesFilterContainOilOnly()
                || (!CollectionUtils.isEmpty(filters.getPlanBatchTypes())
                    && !filters.getPlanBatchTypes().contains(PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION)
                    && !filters.getPlanBatchTypes().contains(PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION))) {
            soldInfo = new PlanBatchSoldInfo();
        } else {
            soldInfo = planBatchService.getSoldInfo(filters.toSoldInfoSearchCriteria());
        }
    }

    private void fillLabelsForTransportationOrders() {
        for (PlanBatchReportDto planBatch : items) {
            planBatch.setTransportationOrderHyperLinkLabel(
                    getLabelForTransportationOrderHyperlink(planBatch));
        }
    }

    public PlanBatchDto getAndOpenTransportDocumentsTab(Integer id) {
        clickHiddenRedirectOnTransportDocumentsTabButton();
        return planBatchService.get(id);
    }

    private void clickHiddenRedirectOnTransportDocumentsTabButton() {
        String clickRedirectButton = "document.getElementsByClassName('transportDocumentsTabLink')[0].click()";
        Ajax.oncomplete(clickRedirectButton);
    }

    public PlanBatchDto get(Integer id) {
        clickHiddenRedirectOnGeneralInfoTabButton();
        return planBatchService.get(id);
    }

    public String getShippingPeriodName() {
        val locale = localeController.getLocale();

        if (filters.getShippingPeriodType() == ShippingPeriodType.MONTH) {
            return FormatUtils.getLocalizedYearMonth(filters.getShippingPeriod(), locale);
        }

        return FormatUtils
                .getLocalizedPeriod(filters.getShippingMonthSince(), filters.getShippingMonthTill(), locale);
    }

    public boolean isCargoTypesFilterNotContainOil() {
        return filters.isCargoTypeFilled() && !filters.cargoTypes.contains(CargoType.OIL);
    }

    public boolean isCargoTypesFilterContainOilOnly() {
        return filters.isCargoTypeFilled()
                && filters.cargoTypes.size() == 1 && filters.cargoTypes.contains(CargoType.OIL);
    }

    public boolean isCargoTypesFilterContainOilProductOnly() {
        return filters.isCargoTypeFilled()
                && filters.cargoTypes.size() == 1 && filters.cargoTypes.contains(CargoType.OIL_PRODUCT);
    }

    private void clickHiddenRedirectOnGeneralInfoTabButton() {
        String clickRedirectButton = "document.getElementsByClassName('generalInfoTabLink')[0].click()";
        Ajax.oncomplete(clickRedirectButton);
    }

    public PlanBatchDto copy(Integer id) {
        clickHiddenRedirectOnGeneralInfoTabButton();
        return copyStrategy.copy(planBatchService.get(id));
    }

    public void onCargoTypeClassificationChange() {
        List<CargoType> availableValues = availableCargoTypes
                .getValuesByClassification(filters.cargoTypeClassification);

        filters.setCargoTypes(filters.getCargoTypeValue(availableValues));

        onCargoTypeChange();
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
    }

    private String getLabelForTransportationOrderHyperlink(PlanBatchReportDto planBatch) {
        TransportationOrderDto lastUnloadedOrder = planBatch.getLastUnloadedOrder();

        if (canBeOrderCreated(planBatch) || canBeOrderCorrected(planBatch)) {
            StringJoiner hyperlinkLabelJoiner = new StringJoiner(System.lineSeparator());

            if (lastUnloadedOrder == null) {
                return applicationBundle.getString("createOrder");
            } else {
                String name = transportationOrderNamingHelper.getFormattedName(
                        lastUnloadedOrder.getNumber(), lastUnloadedOrder.getChangeNumber());
                hyperlinkLabelJoiner.add(name);
            }

            if (planBatch.isModified()) {
                hyperlinkLabelJoiner.add(applicationBundle.getString("correctOrder"));
            }

            return hyperlinkLabelJoiner.toString();
        }

        return null;
    }

    private boolean canBeOrderCreated(PlanBatchReportDto planBatchReport) {
        var lastPlacedOrder = planBatchReport.getLastUnloadedOrder();

        if (lastPlacedOrder != null || planBatchReport.isDeleted()) {
            return false;
        }

        return planBatchReport.isTransportable();
    }

    private boolean canBeOrderCorrected(PlanBatchReportDto planBatchReport) {
        var lastPlacedOrder = planBatchReport.getLastUnloadedOrder();

        if (lastPlacedOrder == null) {
            return false;
        }

        return planBatchReport.isTransportable();
    }

    public boolean shouldBeHighlighted(PlanBatchReportDto planBatch) {
        if (planBatch == null || !(canBeOrderCreated(planBatch) || canBeOrderCorrected(planBatch))) {
            return false;
        }

        TransportationOrderDto lastUnloadedOrder = planBatch.getLastUnloadedOrder();

        return lastUnloadedOrder == null || planBatch.isModified();
    }

    public void exportPlanBatches() {
        List<Integer> planBatchIds = items.stream()
                .filter(PlanBatchReportDto::isCompleteDocument)
                .filter(PlanBatchReportDto::isSelected)
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toList());

        if (planBatchIds.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        exportPlanBatches(planBatchIds);
    }

    private void exportPlanBatches(List<Integer> planBatchIds) {
        RequestStatus requestStatus = planBatchService.exportPlanBatches(planBatchIds);
        if (requestStatus.hasMessages()) {
            ToastAssistant.showInfo(requestStatus.getMessage(messagesBundle));
        }
    }

    public void exportPlanBatch(Integer planBatchId) {
        exportPlanBatches(List.of(planBatchId));
    }

    public void exportPlanBatchLinks(Integer planBatchId) {
        planBatchService.exportPlanBatchLinks(planBatchId);
    }

    public void exportPaymentAssignment(UUID transportationOrderId) {
        shippingDocumentIntegrationService.exportPaymentAssignment(transportationOrderId);
    }

    public void exportRouteTelegram(UUID transportationOrderId) {
        shippingDocumentIntegrationService.exportRouteTelegram(transportationOrderId);
    }

    public void exportFreightCosts() {
        if (selectedItem == null) {
            throw new IllegalStateException("Plan batch not selected to freight cost recalculate");
        }

        RequestStatus requestStatus = freightCostService.recalculateFreightCosts(selectedItem.getId());

        if (requestStatus.hasMessages()) {
            if (requestStatus.isFailure()) {
                ToastAssistant.showError(requestStatus.getMessage(messagesBundle));
            } else {
                ToastAssistant.showInfo(requestStatus.getMessage(messagesBundle));
            }
        }
    }

    public String buildFreightCostsInfo() {
        if (selectedItem == null) {
            return "";
        }

        RequestStatus requestStatus = freightCostService.checkFreightCostsInfo(selectedItem.getId());
        StringJoiner message = new StringJoiner(System.lineSeparator());

        if (requestStatus.hasMessages()) {
            message.add(requestStatus.getMessage(messagesBundle));
        }

        return message.add(messagesBundle.getString("areYouSureToSendFreightCostsToLukoilImsManually"))
                .toString();
    }

    public void delete(Integer planBatchId) {
        RequestResult<PlanBatch> result = planBatchService.markDeleted(planBatchId);

        if (result.isFailure() && !result.getMessages().isEmpty()) {
            result.getMessages()
                    .forEach(m -> ToastAssistant.showError(messagesBundle.getString(m)));
        }
    }

    public void deleteFreightCosts(UUID shippingDocumentId) {
        RequestStatus requestStatus = freightCostService.deleteFreightCosts(shippingDocumentId);

        if (requestStatus.hasMessages()) {
            if (requestStatus.isFailure()) {
                ToastAssistant.showError(requestStatus.getMessage(messagesBundle));
            } else {
                ToastAssistant.showInfo(requestStatus.getMessage(messagesBundle));
            }
        }
    }

    public void onSubsoilTractIncludedChange() {
        if (Boolean.FALSE.equals(filters.subsoilTractsIncluded)) {
            filters.setSubsoilTract(null);
        }
    }

    public void prepareReport() {
        report = planBatchService.getPlanBatchPrintedFormReport(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(report)) {
            String errorString = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(errorString);
            return;
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('planBatchesForm:planBatchesWrapper:"
                + "hiddenPlanBatchesDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (!CollectionUtils.isEmpty(report)) {
            List<YearMonth> shippingDates;

            if (filters.getShippingPeriodType() == ShippingPeriodType.MONTH) {
                shippingDates = List.of(filters.getShippingPeriod());
            } else {
                shippingDates = List.of(filters.getShippingMonthSince(), filters.getShippingMonthTill());
            }

            excelExporter.downloadReport(report, shippingDates);
        }
        report = Collections.emptyList();
    }

    private StringJoiner validateSelectedPlanBatches(Collection<PlanBatchReportDto> selected) {
        StringJoiner messages = new StringJoiner(LINE_BREAK);

        if (CollectionUtils.isEmpty(selected)) {
            messages.add(messagesBundle.getString("selectEntitiesToCreateTransshipmentActs"));
        }

        boolean planBatchTypesValid = selected.stream()
                .allMatch(p -> p.getPlanBatchType() == PlanBatchType.AGENT_OIL);

        if (!planBatchTypesValid) {
            messages.add(messagesBundle.getString("selectedPlanBatchesWithDifferentTypes"));
        }

        boolean businessOperationsValid = selected.stream()
                .map(PlanBatchReportDto::getBusinessOperation)
                .distinct()
                .count() < 2;

        if (!businessOperationsValid) {
            messages.add(messagesBundle.getString("selectedPlanBatchesWithDifferentBusinessOperations"));
        }

        List<Integer> planBatchWithIncorrectBusinessOperationIds = selected.stream()
                .filter(p -> !businessOperationsKeeper.getByCode(p.getBusinessOperation().getCode())
                        .getShipmentCondition()
                        .isPipe())
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toUnmodifiableList());

        if (!CollectionUtils.isEmpty(planBatchWithIncorrectBusinessOperationIds)) {
            String ids = StringUtils.join(", ", planBatchWithIncorrectBusinessOperationIds);
            messages.add(format(messagesBundle.getString("invalidBusinessOperationForPlanBatches"), ids));
        }

        return messages;
    }

    public void createAgentTransshipmentActs() {
        List<PlanBatchReportDto> selectedPlanBatchReports = items.stream()
                .filter(PlanBatchReportDto::isSelected)
                .filter(PlanBatchReportDto::isCompleteDocument)
                .filter(p -> !p.isDeleted())
                .collect(Collectors.toList());

        StringJoiner errorMessages = validateSelectedPlanBatches(selectedPlanBatchReports);
        if (errorMessages.length() > 0) {
            ToastAssistant.showError(errorMessages.toString());
            return;
        }

        List<Integer> selectedPlanBatches = selectedPlanBatchReports.stream()
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toUnmodifiableList());

        TransshipmentActPlacementResult transshipmentActPlacementResult =
                transshipmentActPlacementService.createAgentTransshipmentActs(selectedPlanBatches,
                        messagesBundle,
                        filters.getCurrentUser().getUsername(),
                        filters.getCurrentUser().getEnclosedInformation().getCompanyId());

        String info = StringUtils.join(LINE_BREAK, transshipmentActPlacementResult.getInfo());
        if (info.length() > 0) {
            ToastAssistant.showInfo(info);
        }

        String errors = StringUtils.join(LINE_BREAK, transshipmentActPlacementResult.getErrors());
        if (errors.length() > 0) {
            ToastAssistant.showError(errors);
        }
    }

    public void requestFreightCostsExternalLinkedDocuments() {
        val selectedItems = items.stream()
                .filter(PlanBatchReportDto::isSelected)
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toSet());

        if (selectedItems.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        val result = shippingDocumentIntegrationService.requestFreightCostsLinkedDocuments(selectedItems);

        if (result.hasMessages()) {
            ToastAssistant.showInfo(result.getMessage(messagesBundle, LINE_BREAK));
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class PlanBatchSummaryInfo extends SummaryInfo<PlanBatchReportDto> {

        final boolean calculateFull;

        BigDecimal acceptedGrossVolume = BigDecimal.ZERO;
        BigDecimal shippedGrossVolume = BigDecimal.ZERO;
        BigDecimal acceptedNetVolume = BigDecimal.ZERO;
        BigDecimal shippedNetVolume = BigDecimal.ZERO;
        BigDecimal acceptedNetLeftVolume = BigDecimal.ZERO;
        BigDecimal shippedNetLeftVolume = BigDecimal.ZERO;
        BigDecimal volume = BigDecimal.ZERO;
        BigDecimal reconciliationActualMass = BigDecimal.ZERO;
        BigDecimal acceptedGostVolume = BigDecimal.ZERO;
        BigDecimal shippedGostVolume = BigDecimal.ZERO;
        BigDecimal acceptedBarrelVolume = BigDecimal.ZERO;
        BigDecimal shippedBarrelVolume = BigDecimal.ZERO;
        BigDecimal headMass = BigDecimal.ZERO;
        BigDecimal tailMass = BigDecimal.ZERO;
        BigDecimal reconciliationRouteTelegramMass = BigDecimal.ZERO;

        protected PlanBatchSummaryInfo() {
            super();

            calculateFull = true;
        }

        public PlanBatchSummaryInfo(Predicate<PlanBatchReportDto> selectedFilter) {
            super(selectedFilter);

            calculateFull = false;
        }

        @Override
        protected void resetValues() {
            acceptedGrossVolume = BigDecimal.ZERO;
            shippedGrossVolume = BigDecimal.ZERO;
            acceptedNetVolume = BigDecimal.ZERO;
            shippedNetVolume = BigDecimal.ZERO;
            acceptedNetLeftVolume = BigDecimal.ZERO;
            shippedNetLeftVolume = BigDecimal.ZERO;
            volume = BigDecimal.ZERO;
            reconciliationActualMass = BigDecimal.ZERO;
            acceptedGostVolume = BigDecimal.ZERO;
            shippedGostVolume = BigDecimal.ZERO;
            acceptedBarrelVolume = BigDecimal.ZERO;
            shippedBarrelVolume = BigDecimal.ZERO;
            headMass = BigDecimal.ZERO;
            tailMass = BigDecimal.ZERO;
            reconciliationRouteTelegramMass = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(PlanBatchReportDto item) {
            // Подсчет выполняется всегда: и для выбранных записей, и для обычных.
            volume = sum(item, volume, PlanBatchReportDto::getVolume);
            reconciliationActualMass = sum(item, reconciliationActualMass,
                    PlanBatchReportDto::getReconciliationActualMass);
            reconciliationRouteTelegramMass = sum(item, reconciliationRouteTelegramMass,
                    PlanBatchReportDto::getReconciliationRouteTelegramMass);
            headMass = sum(item, headMass, PlanBatchReportDto::getQuantityIn);
            tailMass = sum(item, tailMass, PlanBatchReportDto::getQuantityOut);

            // Подсчет только для обычных записей.
            // В случае с выбранными записями, данные для этих полей не пересчитываются.
            if (calculateFull) {
                acceptedGrossVolume = sum(item, acceptedGrossVolume,
                        extractAcceptedVolume(PlanBatchReportDto.VolumeInfo::getGrossVolume));
                shippedGrossVolume = sum(item, shippedGrossVolume,
                        extractShippedVolume(PlanBatchReportDto.VolumeInfo::getGrossVolume));
                acceptedNetVolume = sum(item, acceptedNetVolume,
                        extractAcceptedVolume(PlanBatchReportDto.VolumeInfo::getNetVolume));
                shippedNetVolume = sum(item, shippedNetVolume,
                        extractShippedVolume(PlanBatchReportDto.VolumeInfo::getNetVolume));
                acceptedNetLeftVolume = sum(item, acceptedNetLeftVolume,
                        extractAcceptedVolume(PlanBatchReportDto.VolumeInfo::getNetLeftVolume));
                shippedNetLeftVolume = sum(item, shippedNetLeftVolume,
                        extractShippedVolume(PlanBatchReportDto.VolumeInfo::getNetLeftVolume));
                acceptedGostVolume = sum(item, acceptedGostVolume,
                        extractAcceptedVolume(PlanBatchReportDto.VolumeInfo::getGostVolume));
                shippedGostVolume = sum(item, shippedGostVolume,
                        extractShippedVolume(PlanBatchReportDto.VolumeInfo::getGostVolume));
                acceptedBarrelVolume = sum(item, acceptedBarrelVolume,
                        extractAcceptedVolume(PlanBatchReportDto.VolumeInfo::getBarrelVolume));
                shippedBarrelVolume = sum(item, shippedBarrelVolume,
                        extractShippedVolume(PlanBatchReportDto.VolumeInfo::getBarrelVolume));
            }
        }

        private Function<PlanBatchReportDto, BigDecimal> extractShippedVolume(
                Function<PlanBatchReportDto.VolumeInfo, BigDecimal> volumeExtractor) {

            return extract(PlanBatchReportDto::getShippedVolume, volumeExtractor);
        }

        private Function<PlanBatchReportDto, BigDecimal> extractAcceptedVolume(
                Function<PlanBatchReportDto.VolumeInfo, BigDecimal> volumeExtractor) {

            return extract(PlanBatchReportDto::getAcceptedVolume, volumeExtractor);
        }

        private Function<PlanBatchReportDto, BigDecimal> extract(
                Function<PlanBatchReportDto, PlanBatchReportDto.VolumeInfo> volumeInfoExtractor,
                Function<PlanBatchReportDto.VolumeInfo, BigDecimal> volumeExtractor) {

            return i -> extractField(volumeInfoExtractor.apply(i), volumeExtractor);
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<String> templateFilter;
        final WorkplaceFilter<Collection<PlanBatchType>> planBatchTypesFilter;
        final WorkplaceFilter<CargoTypeClassification> cargoTypeClassificationFilter;
        final WorkplaceFilter<Collection<CargoType>> cargoTypesFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> producersFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> buyersFilter;
        final WorkplaceFilter<Collection<SalesPlaceDto>> salesPlacesFilter;
        final WorkplaceFilter<String> enlargedDirectionNameTemplateFilter;
        final WorkplaceFilter<ShippingPeriodType> shippingPeriodTypeFilter;
        final WorkplaceFilter<YearMonth> shippingPeriodFilter;
        final WorkplaceFilter<YearMonth> shippingMonthSinceFilter;
        final WorkplaceFilter<YearMonth> shippingMonthTillFilter;
        final WorkplaceFilter<ContractDto> purchaseContractFilter;
        final WorkplaceFilter<ContractDto> salesContractFilter;
        final WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        final WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        final WorkplaceFilter<Collection<BusinessOperationDto>> businessOperationFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> resourceOwnersFilter;
        final WorkplaceFilter<Collection<RouteNodeDto>> departurePointsFilter;
        final WorkplaceFilter<Boolean> headLossCalculatedFilter;
        final WorkplaceFilter<SubsoilTractDto> subsoilTractFilter;
        final WorkplaceFilter<Boolean> subsoilTractsIncludedFilter;
        final WorkplaceFilter<Market> marketFilter;
        final WorkplaceFilter<PaymentOrderStatus> paymentOrderStatusFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;
        final WorkplaceFilter<String> executiveFilter;
        final WorkplaceFilter<String> nominationPositionFilter;
        final WorkplaceFilter<Collection<TransferStatus>> paymentAssignmentTransferStatusesFilter;
        final WorkplaceFilter<Collection<TransferStatus>> routeTelegramTransferStatusesFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;

        final User currentUser;
        final ResourceBundle messagesBundle;
        String template;
        List<PlanBatchType> planBatchTypes;
        CargoTypeClassification cargoTypeClassification;
        List<CargoType> cargoTypes;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        Collection<CounterpartyDto> producers;
        Collection<CounterpartyDto> buyers;
        Collection<SalesPlaceDto> salesPlaces;
        String enlargedDirectionNameTemplate;
        ShippingPeriodType shippingPeriodType;
        YearMonth shippingPeriod;
        YearMonth shippingMonthSince;
        YearMonth shippingMonthTill;
        ContractDto purchaseContract;
        ContractDto salesContract;
        ShipmentConditionDto shipmentCondition;
        List<TransferStatus> transferStatuses;
        List<BusinessOperationDto> businessOperations;
        List<CounterpartyDto> resourceOwners;
        Collection<RouteNodeDto> departurePoints;
        Boolean headLossCalculated;
        SubsoilTractDto subsoilTract;
        Boolean subsoilTractsIncluded;
        Market market;
        PaymentOrderStatus paymentOrderStatus;
        boolean showDeleted;
        String executive;
        String nominationPosition;

        AvailableCargoTypes availableCargoTypes;
        List<TransferStatus> paymentAssignmentTransferStatuses;
        List<TransferStatus> routeTelegramTransferStatuses;
        Collection<TankerDto> tankers;


        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       UserService userService,
                       AvailableCargoTypes availableCargoTypes,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       SalesPlacesFilterConverter salesPlacesFilterConverter,
                       ContractFilterConverter contractFilterConverter,
                       ShipmentConditionFilterConverter shipmentConditionConverter,
                       BusinessOperationsFilterConverter businessOperationsFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       RouteNodesFilterConverter routeNodesFilterConverter,
                       SubsoilTractFilterConverter subsoilTractFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       ResourceBundle messagesBundle) {

            this.workplaceSettings = workplaceSettings;
            this.currentUser = userService.build(currentUser.getId(), true);
            this.availableCargoTypes = availableCargoTypes;
            this.messagesBundle = messagesBundle;

            templateFilter = WorkplaceFilter.ofString("templateFilter");
            planBatchTypesFilter = WorkplaceFilter.ofEnumCollection("planBatchTypesFilter", PlanBatchType.class);
            cargoTypeClassificationFilter = WorkplaceFilter.ofEnum("cargoTypeClassificationFilter",
                    CargoTypeClassification.class);
            cargoTypesFilter = WorkplaceFilter.ofEnumCollection("cargoTypesFilter", CargoType.class);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            producersFilter = new WorkplaceFilter<>("producersFilter", counterpartiesFilterConverter);
            buyersFilter = new WorkplaceFilter<>("buyersFilter", counterpartiesFilterConverter);
            salesPlacesFilter = new WorkplaceFilter<>("salesPlacesFilter", salesPlacesFilterConverter);
            enlargedDirectionNameTemplateFilter = WorkplaceFilter.ofString("enlargedDirectionNameTemplateFilter");
            shippingPeriodTypeFilter = WorkplaceFilter.ofEnum("shippingPeriodTypeFilter", ShippingPeriodType.class);
            shippingPeriodFilter = WorkplaceFilter.ofYearMonth("shippingPeriodFilter");
            shippingMonthSinceFilter = WorkplaceFilter.ofYearMonth("shippingMonthSinceFilter");
            shippingMonthTillFilter = WorkplaceFilter.ofYearMonth("shippingMonthTillFilter");
            purchaseContractFilter = new WorkplaceFilter<>("purchaseContractFilter", contractFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);
            shipmentConditionFilter = new WorkplaceFilter<>("shipmentConditionFilter", shipmentConditionConverter);
            transferStatusesFilter = WorkplaceFilter.ofEnumCollection("transferStatusesFilter", TransferStatus.class);
            businessOperationFilter = new WorkplaceFilter<>("businessOperationFilter",
                    businessOperationsFilterConverter);
            resourceOwnersFilter = new WorkplaceFilter<>("resourceOwnersFilter", counterpartiesFilterConverter);
            departurePointsFilter = new WorkplaceFilter<>("departurePointsFilter", routeNodesFilterConverter);
            headLossCalculatedFilter = WorkplaceFilter.ofBoolean("headLossCalculatedFilter");
            subsoilTractFilter = new WorkplaceFilter<>("subsoilTractFilter", subsoilTractFilterConverter);
            subsoilTractsIncludedFilter = WorkplaceFilter.ofBoolean("subsoilTractsIncludedFilter");
            marketFilter = WorkplaceFilter.ofEnum("marketFilter", Market.class);
            paymentOrderStatusFilter = WorkplaceFilter.ofEnum("paymentOrderStatusFilter", PaymentOrderStatus.class);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            executiveFilter = WorkplaceFilter.ofString("executiveFilter");
            nominationPositionFilter = WorkplaceFilter.ofString("nominationPositionFilter");
            paymentAssignmentTransferStatusesFilter = WorkplaceFilter.ofEnumCollection(
                    "paymentAssignmentTransferStatusesFilter", TransferStatus.class);
            routeTelegramTransferStatusesFilter = WorkplaceFilter.ofEnumCollection(
                    "routeTelegramTransferStatusesFilter", TransferStatus.class);
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);
            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            planBatchTypes = new ArrayList<>(workplaceSettings.getFilterValue(planBatchTypesFilter)
                    .orElseGet(ArrayList::new));
            cargoTypeClassification = getCargoTypeClassificationValue(availableCargoTypes.getValuesClassifications());
            cargoTypes = getCargoTypeValue(availableCargoTypes.getValuesByClassification(cargoTypeClassification));
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            producers = new ArrayList<>(workplaceSettings.getFilterValue(producersFilter)
                    .orElseGet(ArrayList::new));
            buyers = new ArrayList<>(workplaceSettings.getFilterValue(buyersFilter)
                    .orElseGet(ArrayList::new));
            salesPlaces = new ArrayList<>(workplaceSettings.getFilterValue(salesPlacesFilter)
                    .orElseGet(ArrayList::new));
            enlargedDirectionNameTemplate = workplaceSettings.getFilterValue(enlargedDirectionNameTemplateFilter)
                    .orElse(null);
            shippingPeriodType = workplaceSettings.getFilterValue(shippingPeriodTypeFilter)
                    .orElse(ShippingPeriodType.MONTH);
            shippingPeriod = workplaceSettings.getFilterValue(shippingPeriodFilter)
                    .orElseGet(YearMonth::now);
            shippingMonthSince = workplaceSettings.getFilterValue(shippingMonthSinceFilter)
                    .orElseGet(YearMonth::now);
            shippingMonthTill = workplaceSettings.getFilterValue(shippingMonthTillFilter)
                    .orElseGet(YearMonth::now);
            purchaseContract = workplaceSettings.getFilterValue(purchaseContractFilter)
                    .orElse(null);
            salesContract = workplaceSettings.getFilterValue(salesContractFilter)
                    .orElse(null);
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            transferStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transferStatusesFilter)
                    .orElseGet(ArrayList::new));
            businessOperations = new ArrayList<>(workplaceSettings.getFilterValue(businessOperationFilter)
                    .orElseGet(ArrayList::new));
            resourceOwners = new ArrayList<>(workplaceSettings.getFilterValue(resourceOwnersFilter)
                    .orElseGet(ArrayList::new));
            departurePoints = new ArrayList<>(workplaceSettings.getFilterValue(departurePointsFilter)
                    .orElseGet(ArrayList::new));
            headLossCalculated = workplaceSettings.getFilterValue(headLossCalculatedFilter)
                    .orElse(null);
            subsoilTract = workplaceSettings.getFilterValue(subsoilTractFilter)
                    .orElse(null);
            subsoilTractsIncluded = workplaceSettings.getFilterValue(subsoilTractsIncludedFilter)
                    .orElse(null);
            market = workplaceSettings.getFilterValue(marketFilter)
                    .orElse(null);
            paymentOrderStatus = workplaceSettings.getFilterValue(paymentOrderStatusFilter)
                    .orElse(null);
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
            executive = workplaceSettings.getFilterValue(executiveFilter)
                    .orElse(null);
            nominationPosition = workplaceSettings.getFilterValue(nominationPositionFilter)
                    .orElse(null);
            paymentAssignmentTransferStatuses = new ArrayList<>(workplaceSettings
                    .getFilterValue(paymentAssignmentTransferStatusesFilter)
                    .orElseGet(ArrayList::new));
            routeTelegramTransferStatuses = new ArrayList<>(workplaceSettings
                    .getFilterValue(routeTelegramTransferStatusesFilter)
                    .orElseGet(ArrayList::new));
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(planBatchTypesFilter, planBatchTypes);
            workplaceSettings.setFilterValue(cargoTypeClassificationFilter, cargoTypeClassification);
            workplaceSettings.setFilterValue(cargoTypesFilter, cargoTypes);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(producersFilter, producers);
            workplaceSettings.setFilterValue(buyersFilter, buyers);
            workplaceSettings.setFilterValue(salesPlacesFilter, salesPlaces);
            workplaceSettings.setFilterValue(enlargedDirectionNameTemplateFilter, enlargedDirectionNameTemplate);
            workplaceSettings.setFilterValue(shippingPeriodTypeFilter, shippingPeriodType);
            workplaceSettings.setFilterValue(shippingPeriodFilter, shippingPeriod);
            workplaceSettings.setFilterValue(shippingMonthSinceFilter, shippingMonthSince);
            workplaceSettings.setFilterValue(shippingMonthTillFilter, shippingMonthTill);
            workplaceSettings.setFilterValue(purchaseContractFilter, purchaseContract);
            workplaceSettings.setFilterValue(salesContractFilter, salesContract);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(transferStatusesFilter, transferStatuses);
            workplaceSettings.setFilterValue(businessOperationFilter, businessOperations);
            workplaceSettings.setFilterValue(resourceOwnersFilter, resourceOwners);
            workplaceSettings.setFilterValue(departurePointsFilter, departurePoints);
            workplaceSettings.setFilterValue(headLossCalculatedFilter, headLossCalculated);
            workplaceSettings.setFilterValue(subsoilTractFilter, subsoilTract);
            workplaceSettings.setFilterValue(subsoilTractsIncludedFilter, subsoilTractsIncluded);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(paymentOrderStatusFilter, paymentOrderStatus);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(executiveFilter, executive);
            workplaceSettings.setFilterValue(nominationPositionFilter, nominationPosition);
            workplaceSettings.setFilterValue(paymentAssignmentTransferStatusesFilter,
                    paymentAssignmentTransferStatuses);
            workplaceSettings.setFilterValue(routeTelegramTransferStatusesFilter, routeTelegramTransferStatuses);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            template = null;
            planBatchTypes = new ArrayList<>();
            cargoTypeClassification = getDefaultCargoTypeClassification(availableCargoTypes.getValuesClassifications());
            cargoTypes = getDefaultCargoTypes(availableCargoTypes.getValuesByClassification(cargoTypeClassification));
            mtrNode = null;
            oilType = null;
            producers = new ArrayList<>();
            buyers = new ArrayList<>();
            salesPlaces = new ArrayList<>();
            enlargedDirectionNameTemplate = null;
            shippingPeriodType = ShippingPeriodType.MONTH;
            shippingPeriod = YearMonth.now();
            shippingMonthSince = YearMonth.now();
            shippingMonthTill = YearMonth.now();
            purchaseContract = null;
            salesContract = null;
            shipmentCondition = null;
            transferStatuses = new ArrayList<>();
            businessOperations = new ArrayList<>();
            resourceOwners = new ArrayList<>();
            departurePoints = new ArrayList<>();
            headLossCalculated = null;
            subsoilTract = null;
            subsoilTractsIncluded = null;
            market = null;
            paymentOrderStatus = null;
            showDeleted = false;
            executive = null;
            nominationPosition = null;
            tankers = new ArrayList<>();
        }

        public PlanBatchSearchCriteria toSearchCriteria() {
            PlanBatchSearchCriteria.PlanBatchSearchCriteriaBuilder builder = getSearchCriteriaBuilder()
                    .shippingPeriodType(shippingPeriodType)
                    .shippingPeriod(shippingPeriod)
                    .shippingMonthSince(shippingMonthSince)
                    .shippingMonthTill(shippingMonthTill)
                    .nominationPosition(strip(nominationPosition))
                    .planBatchTypes(planBatchTypes);

            return builder.build();
        }

        public PlanBatchSearchCriteria toSoldInfoSearchCriteria() {
            PlanBatchSearchCriteria.PlanBatchSearchCriteriaBuilder builder = getSearchCriteriaBuilder()
                    .planBatchTypes(getSoldInfoPlanBatchTypes());

            if (shippingPeriodType == ShippingPeriodType.MONTH) {
                builder.shippingPeriod(shippingPeriod);
            } else {
                builder.shippingMonthSince(shippingMonthSince)
                        .shippingMonthTill(shippingMonthTill);
            }

            return builder.build();
        }

        private List<PlanBatchType> getSoldInfoPlanBatchTypes() {
            return Stream.of(PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION,
                            PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION)
                    .filter(type -> planBatchTypes.isEmpty() || planBatchTypes.contains(type))
                    .toList();
        }

        private PlanBatchSearchCriteria.PlanBatchSearchCriteriaBuilder getSearchCriteriaBuilder() {
            List<UUID> resourceOwnerIds = resourceOwners.stream()
                    .map(CounterpartyDto::getId)
                    .collect(Collectors.toList());

            return PlanBatchSearchCriteria.builder()
                    .username(currentUser.getUsername())
                    .template(strip(template))
                    .cargoTypes(cargoTypes)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .producerIds(extractIds(producers))
                    .buyerIds(extractIds(buyers))
                    .salesPlacesIds(extractIds(salesPlaces))
                    .enlargedDirectionNameTemplate(strip(enlargedDirectionNameTemplate))
                    .purchaseContract(purchaseContract)
                    .salesContract(salesContract)
                    .shipmentCondition(shipmentCondition)
                    .transferStatuses(transferStatuses)
                    .businessOperations(businessOperations)
                    .resourceOwnerIds(resourceOwnerIds)
                    .departurePointIds(extractIds(departurePoints))
                    .headLossCalculated(headLossCalculated)
                    .subsoilTract(subsoilTract)
                    .subsoilTractsIncluded(subsoilTractsIncluded)
                    .market(market)
                    .paymentOrderStatus(paymentOrderStatus)
                    .showDeleted(showDeleted)
                    .executive(strip(executive))
                    .paymentAssignmentTransferStatuses(paymentAssignmentTransferStatuses)
                    .routeTelegramTransferStatuses(routeTelegramTransferStatuses)
                    .tankerIds(extractIds(tankers));
        }

        boolean isCargoTypeFilled() {
            return !CollectionUtils.isEmpty(cargoTypes);
        }

        String getPeriodValidationMessage() {
            return shippingPeriodType == ShippingPeriodType.PERIOD
                        && PeriodValidator.isExceedsMaxMonths(shippingMonthSince,
                            shippingMonthTill,
                            EXTENDED_PERIOD_LIMIT)
                    ? format(messagesBundle.getString("periodExceedsMaxMonths"), EXTENDED_PERIOD_LIMIT)
                    : null;
        }

        private CargoTypeClassification getCargoTypeClassificationValue(List<CargoTypeClassification> availableValues) {
            Optional<CargoTypeClassification> savedValue
                    = workplaceSettings.getFilterValue(cargoTypeClassificationFilter);

            if (savedValue.isPresent() && availableValues.contains(savedValue.get())) {
                return savedValue.get();
            }

            return getDefaultCargoTypeClassification(availableValues);
        }

        private CargoTypeClassification getDefaultCargoTypeClassification(
                List<CargoTypeClassification> availableValues) {
            return availableValues.stream()
                    .findFirst()
                    .orElse(null);
        }

        private List<CargoType> getCargoTypeValue(List<CargoType> availableValues) {
            Optional<Collection<CargoType>> savedValue = workplaceSettings.getFilterValue(cargoTypesFilter);

            if (savedValue.isPresent() && availableValues.containsAll(savedValue.get())) {
                return new ArrayList<>(savedValue.get());
            }

            return getDefaultCargoTypes(availableValues);
        }

        private List<CargoType> getDefaultCargoTypes(List<CargoType> availableValues) {
            return availableValues.size() == 1
                    ? availableValues
                    : new ArrayList<>();
        }

        String validateFilters() {
            if (!isCargoTypeFilled()) {
                return messagesBundle.getString("needChooseCargoType");
            }

            String periodValidationMessage = getPeriodValidationMessage();
            if (!StringUtils.isBlank(periodValidationMessage)) {
                return periodValidationMessage;
            }

            return null;
        }
    }
}
