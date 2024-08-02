package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentIntegrationService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPlacementResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPlacementService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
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
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.web.businessoperations.BusinessOperations;
import com.icicall.lukoil.superproject.web.converters.BusinessOperationsFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CargoTypeClassificationFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CargoTypesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MarketFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.PaymentOrderStatusFilterConverter;
import com.icicall.lukoil.superproject.web.converters.PlanBatchTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.SalesPlaceConverter;
import com.icicall.lukoil.superproject.web.converters.ShipmentConditionConverter;
import com.icicall.lukoil.superproject.web.converters.ShippingPeriodTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.SubsoilTractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransferStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.planbatches.PlanBatchExcelExporter;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.FormatUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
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
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.sum;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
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
    final ResourceBundle enumsBundle;
    final BusinessOperations businessOperationsKeeper;
    final DataTableContextSorter dataTableContextSorter;
    final CounterpartyService counterpartyService;
    final TransshipmentActPlacementService transshipmentActPlacementService;
    final PlanBatchExcelExporter excelExporter;
    final AvailableCargoTypes availableCargoTypes;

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

    boolean viewIsCreated = false;

    @PostConstruct
    private void init() {
        resourceOwners = counterpartyService.getAll(CounterpartySearchCriteria.builder()
                .role(Role.RESOURCE_OWNER)
                .build());

        if (filters.isCargoTypeFilled() && !filters.isPeriodMoreThanYear()) {
            items = planBatchService.getReports(filters.toSearchCriteria());
            fillSoldInfo();
            fillLabelsForTransportationOrders();
            sortItems();
        }

        viewIsCreated = true;
    }

    public List<BusinessOperationDto> getBusinessOperations() {
        return businessOperationsKeeper.getAllValues();
    }

    public void update() {
        String validateMessage = filters.validateFilters();

        if (!StringUtils.isBlank(validateMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validateMessage));
            return;
        }

        allSelected = false;
        items = planBatchService.getReports(filters.toSearchCriteria());
        fillSoldInfo();
        fillLabelsForTransportationOrders();
        sortItems();
        filters.save();
    }

    private void sortItems() {
        final Consumer<List<PlanBatchReportDto>> sorter = this::sortItems;

        dataTableContextSorter.sort(DataTablePath.PLAN_BATCHES, sorter, items, viewIsCreated);
    }

    private void sortItems(List<PlanBatchReportDto> list) {
        list.sort(Comparator.comparing(PlanBatchReportDto::getId, nullsLast(reverseOrder())));
    }

    public void onAllSelected() {
        items.stream()
                .filter(PlanBatchReportDto::isCompleteDocument)
                .forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .filter(PlanBatchReportDto::isCompleteDocument)
                .allMatch(PlanBatchReportDto::isSelected);
    }

    private void fillSoldInfo() {
        if (!isCargoTypesFilterContainOilOnly()
                || (filters.getPlanBatchType() != null
                    && filters.getPlanBatchType() != PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION
                    && filters.getPlanBatchType() != PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION)) {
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
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        if (filters.shippingPeriodType == ShippingPeriodType.MONTH) {
            return FormatUtils.getLocalizedYearMonth(filters.shippingPeriod, locale);
        }

        return String.format("%s - %s", FormatUtils.getLocalizedYearMonth(filters.shippingMonthSince, locale),
                FormatUtils.getLocalizedYearMonth(filters.shippingMonthTill, locale));

    }

    public boolean isCargoTypesFilterNotContainOil() {
        return filters.cargoTypes != null && !filters.cargoTypes.contains(CargoType.OIL);
    }

    public boolean isCargoTypesFilterContainOilOnly() {
        return filters.cargoTypes != null
                && filters.cargoTypes.size() == 1 && filters.cargoTypes.contains(CargoType.OIL);
    }

    public boolean isCargoTypesFilterContainOilProductOnly() {
        return filters.cargoTypes != null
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
        List<CargoType> newValue = availableCargoTypes
                .getValuesByClassification(filters.cargoTypeClassification);

        filters.setCargoTypes(newValue.size() == 1
                ? newValue
                : new ArrayList<>());

        onCargoTypeChange();
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
    }

    public Collection<RequestHistory> getPlanBatchRequestHistory(Integer planBatchId) {
        if (planBatchId != null) {
            return planBatchService.getPlanBatchRequestHistory(planBatchId);
        }
        return Collections.emptyList();
    }

    public Collection<RequestHistory> getPaymentAssignmentRequestHistory(UUID transportationOrderId) {
        if (transportationOrderId != null) {
            return shippingDocumentIntegrationService.getPaymentAssignmentRequestHistory(transportationOrderId);
        }
        return Collections.emptyList();
    }

    public Collection<RequestHistory> getRouteTelegramRequestHistory(UUID transportationOrderId) {
        if (transportationOrderId != null) {
            return shippingDocumentIntegrationService.getRouteTelegramRequestHistory(transportationOrderId);
        }
        return Collections.emptyList();
    }

    private String getLabelForTransportationOrderHyperlink(PlanBatchReportDto planBatch) {
        TransportationOrderDto lastUnloadedOrder = planBatch.getLastUnloadedOrder();

        if (canBeOrderCreated(planBatch) || canBeOrderCorrected(planBatch)) {
            StringJoiner hyperlinkLabelJoiner = new StringJoiner(System.lineSeparator());

            if (lastUnloadedOrder == null) {
                return applicationBundle.getString("createOrder");
            } else if (lastUnloadedOrder.getChangeNumber() == 0) {
                hyperlinkLabelJoiner.add(lastUnloadedOrder.getNumber());
            } else {
                hyperlinkLabelJoiner.add(
                        MessageFormat.format(applicationBundle.getString("correctedTransportationOrder"),
                                lastUnloadedOrder.getNumber(), lastUnloadedOrder.getChangeNumber()));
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

        if (lastPlacedOrder != null) {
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

    public Long getSelectedItems() {
        return items.stream()
                .filter(PlanBatchReportDto::isSelected)
                .count();
    }

    public BigDecimal getSummaryVolume() {
        return sum(items.stream(), PlanBatchReportDto::getVolume);
    }

    public BigDecimal getSummaryVolumeBySelectedItems() {
        return sum(getSelectedStream(), PlanBatchReportDto::getVolume);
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

    private BigDecimal getShippedVolumeSummaryOf(Function<PlanBatchReportDto.VolumeInfo, BigDecimal> mappingFunction) {
        Stream<PlanBatchReportDto.VolumeInfo> volumesStream = items.stream()
                .map(PlanBatchReportDto::getShippedVolume)
                .filter(Objects::nonNull);

        return sum(volumesStream, mappingFunction);
    }

    private BigDecimal getAcceptedVolumeSummaryOf(Function<PlanBatchReportDto.VolumeInfo, BigDecimal> mappingFunction) {
        Stream<PlanBatchReportDto.VolumeInfo> volumesStream = items.stream()
                .map(PlanBatchReportDto::getAcceptedVolume)
                .filter(Objects::nonNull);

        return sum(volumesStream, mappingFunction);
    }

    public BigDecimal getShippedNetVolumeSummary() {
        return getShippedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getNetVolume);
    }

    public BigDecimal getShippedNetLeftVolumeSummary() {
        return getShippedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getNetLeftVolume);
    }

    public BigDecimal getShippedGostVolumeSummary() {
        return getShippedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getGostVolume);
    }

    public BigDecimal getShippedGrossVolumeSummary() {
        return getShippedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getGrossVolume);
    }

    public BigDecimal getShippedBarrelVolumeSummary() {
        return getShippedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getBarrelVolume);
    }

    public BigDecimal getAcceptedNetVolumeSummary() {
        return getAcceptedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getNetVolume);
    }

    public BigDecimal getAcceptedNetLeftVolumeSummary() {
        return getAcceptedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getNetLeftVolume);
    }

    public BigDecimal getAcceptedGostVolumeSummary() {
        return getAcceptedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getGostVolume);
    }

    public BigDecimal getAcceptedGrossVolumeSummary() {
        return getAcceptedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getGrossVolume);
    }

    public BigDecimal getAcceptedBarrelVolumeSummary() {
        return getAcceptedVolumeSummaryOf(PlanBatchReportDto.VolumeInfo::getBarrelVolume);
    }

    public BigDecimal getHeadMassNetSummary() {
        return sum(items.stream(), PlanBatchReportDto::getQuantityIn);
    }

    public BigDecimal getTailMassNetSummary() {
        return sum(items.stream(), PlanBatchReportDto::getQuantityOut);
    }

    public BigDecimal getReconciliationRouteTelegramMassSummary() {
        return sum(items.stream(), PlanBatchReportDto::getReconciliationRouteTelegramMass);
    }

    public BigDecimal getReconciliationActualMassSummary() {
        return sum(items.stream(), PlanBatchReportDto::getReconciliationActualMass);
    }

    public BigDecimal getReconciliationRouteTelegramMassSelected() {
        return sum(getSelectedStream(), PlanBatchReportDto::getReconciliationRouteTelegramMass);
    }

    public BigDecimal getReconciliationActualMassSelected() {
        return sum(getSelectedStream(), PlanBatchReportDto::getReconciliationActualMass);
    }

    private Stream<PlanBatchReportDto> getSelectedStream() {
        return items.stream()
                .filter(PlanBatchReportDto::isSelected);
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

    public void delete(Integer planBatchId) {
        RequestResult<PlanBatch> result = planBatchService.markDeleted(planBatchId);

        if (result.isFailure() && !result.getMessages().isEmpty()) {
            result.getMessages()
                    .forEach(m -> ToastAssistant.showError(messagesBundle.getString(m)));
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

        mapPrintedFormValuesToLocale();

        clickHiddenDownloadButton();
    }

    private void mapPrintedFormValuesToLocale() {
        for (PlanBatchPrintedForm form : report) {
            if (!form.getPlanBatchType().isEmpty()) {
                PlanBatchType planBatchType = PlanBatchType.valueOf(form.getPlanBatchType());
                form.setPlanBatchType(Functions.getEnumDescriptionFromBundle(enumsBundle, planBatchType));
            }

            if (!form.getMarket().isEmpty()) {
                Market market = Market.valueOf(form.getMarket());
                form.setMarket(Functions.getEnumDescriptionFromBundle(enumsBundle, market));
            }

            if (!form.getLoadingStatus().isEmpty()) {
                LoadingStatus loadingStatus = LoadingStatus.valueOf(form.getLoadingStatus());
                form.setLoadingStatus(Functions.getEnumDescriptionFromBundle(enumsBundle, loadingStatus));
            }
        }
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenPlanBatchesDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        List<YearMonth> shippingDates;

        if (filters.shippingPeriodType == ShippingPeriodType.MONTH) {
            shippingDates = List.of(filters.shippingPeriod);
        } else {
            shippingDates = List.of(filters.shippingMonthSince, filters.shippingMonthTill);
        }

        excelExporter.downloadReport(report, shippingDates);
    }

    private StringJoiner validateSelectedPlanBatches(Collection<PlanBatchReportDto> selected) {
        StringJoiner messages = new StringJoiner("<br/>");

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

        String info = StringUtils.join("<br/>", transshipmentActPlacementResult.getInfo());
        if (info.length() > 0) {
            ToastAssistant.showInfo(info);
        }

        String errors = StringUtils.join("<br/>", transshipmentActPlacementResult.getErrors());
        if (errors.length() > 0) {
            ToastAssistant.showError(errors);
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<String> templateFilter;
        WorkplaceFilter<PlanBatchType> planBatchTypeFilter;
        WorkplaceFilter<CargoTypeClassification> cargoTypeClassificationFilter;
        WorkplaceFilter<Collection<CargoType>> cargoTypesFilter;
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<OilTypeDto> oilTypeFilter;
        WorkplaceFilter<CounterpartyDto> producerFilter;
        WorkplaceFilter<SalesPlaceDto> salesPlaceFilter;
        WorkplaceFilter<String> enlargedDirectionNameTemplateFilter;
        WorkplaceFilter<ShippingPeriodType> shippingPeriodTypeFilter;
        WorkplaceFilter<YearMonth> shippingPeriodFilter;
        WorkplaceFilter<YearMonth> shippingMonthSinceFilter;
        WorkplaceFilter<YearMonth> shippingMonthTillFilter;
        WorkplaceFilter<ContractDto> purchaseContractFilter;
        WorkplaceFilter<ContractDto> salesContractFilter;
        WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        WorkplaceFilter<Collection<BusinessOperationDto>> businessOperationFilter;
        WorkplaceFilter<Collection<CounterpartyDto>> resourceOwnersFilter;
        WorkplaceFilter<RouteNodeDto> departurePointFilter;
        WorkplaceFilter<Boolean> headLossCalculatedFilter;
        WorkplaceFilter<SubsoilTractDto> subsoilTractFilter;
        WorkplaceFilter<Boolean> subsoilTractsIncludedFilter;
        WorkplaceFilter<Market> marketFilter;
        WorkplaceFilter<PaymentOrderStatus> paymentOrderStatusFilter;
        WorkplaceFilter<Boolean> showDeletedFilter;
        WorkplaceFilter<String> executiveFilter;

        final User currentUser;
        String template;
        PlanBatchType planBatchType;
        CargoTypeClassification cargoTypeClassification;
        List<CargoType> cargoTypes;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto producer;
        SalesPlaceDto salesPlace;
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
        RouteNodeDto departurePoint;
        Boolean headLossCalculated;
        SubsoilTractDto subsoilTract;
        Boolean subsoilTractsIncluded;
        Market market;
        PaymentOrderStatus paymentOrderStatus;
        boolean showDeleted;
        String executive;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       UserService userService,
                       AvailableCargoTypes availableCargoTypes,
                       StringFilterConverter stringFilterConverter,
                       ShippingPeriodTypeFilterConverter shippingPeriodTypeFilterConverter,
                       PlanBatchTypeFilterConverter planBatchTypeFilterConverter,
                       CargoTypeClassificationFilterConverter cargoTypeClassificationFilterConverter,
                       CargoTypesFilterConverter cargoTypesFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       SalesPlaceConverter salesPlaceConverter,
                       ContractFilterConverter contractFilterConverter,
                       ShipmentConditionConverter shipmentConditionConverter,
                       TransferStatusesFilterConverter transferStatusesFilterConverter,
                       BusinessOperationsFilterConverter businessOperationsFilterConverter,
                       CounterpartiesFilterConverter counterpartiesFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       SubsoilTractFilterConverter subsoilTractFilterConverter,
                       MarketFilterConverter marketFilterConverter,
                       PaymentOrderStatusFilterConverter paymentOrderStatusFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.currentUser = userService.build(currentUser.getId(), true);

            createFilters(stringFilterConverter,
                    shippingPeriodTypeFilterConverter,
                    planBatchTypeFilterConverter,
                    cargoTypeClassificationFilterConverter,
                    cargoTypesFilterConverter,
                    mtrNodeFilterConverter,
                    oilTypeFilterConverter,
                    counterpartyFilterConverter,
                    salesPlaceConverter,
                    contractFilterConverter,
                    shipmentConditionConverter,
                    transferStatusesFilterConverter,
                    businessOperationsFilterConverter,
                    counterpartiesFilterConverter,
                    routeNodeFilterConverter,
                    subsoilTractFilterConverter,
                    marketFilterConverter,
                    paymentOrderStatusFilterConverter);

            setFiltersValues(availableCargoTypes);
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   ShippingPeriodTypeFilterConverter shippingPeriodTypeFilterConverter,
                                   PlanBatchTypeFilterConverter planBatchTypeFilterConverter,
                                   CargoTypeClassificationFilterConverter cargoTypeClassificationFilterConverter,
                                   CargoTypesFilterConverter cargoTypesFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   OilTypeFilterConverter oilTypeFilterConverter,
                                   CounterpartyFilterConverter counterpartyFilterConverter,
                                   SalesPlaceConverter salesPlaceConverter,
                                   ContractFilterConverter contractFilterConverter,
                                   ShipmentConditionConverter shipmentConditionConverter,
                                   TransferStatusesFilterConverter transferStatusesFilterConverter,
                                   BusinessOperationsFilterConverter businessOperationsFilterConverter,
                                   CounterpartiesFilterConverter counterpartiesFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   SubsoilTractFilterConverter subsoilTractFilterConverter,
                                   MarketFilterConverter marketFilterConverter,
                                   PaymentOrderStatusFilterConverter paymentOrderStatusFilterConverter) {

            templateFilter = new WorkplaceFilter<>("templateFilter", stringFilterConverter);
            planBatchTypeFilter = new WorkplaceFilter<>("planBatchTypeFilter", planBatchTypeFilterConverter);
            cargoTypeClassificationFilter
                    = new WorkplaceFilter<>("cargoTypeClassificationFilter",
                    cargoTypeClassificationFilterConverter);
            cargoTypesFilter = new WorkplaceFilter<>("cargoTypesFilter", cargoTypesFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            producerFilter = new WorkplaceFilter<>("producerFilter", counterpartyFilterConverter);
            salesPlaceFilter = new WorkplaceFilter<>("salesPlaceFilter", salesPlaceConverter);
            enlargedDirectionNameTemplateFilter
                    = new WorkplaceFilter<>("enlargedDirectionNameTemplateFilter", stringFilterConverter);
            shippingPeriodTypeFilter
                    = new WorkplaceFilter<>("shippingPeriodTypeFilter", shippingPeriodTypeFilterConverter);
            shippingPeriodFilter = WorkplaceFilter.ofYearMonth("shippingPeriodFilter");
            shippingMonthSinceFilter = WorkplaceFilter.ofYearMonth("shippingMonthSinceFilter");
            shippingMonthTillFilter = WorkplaceFilter.ofYearMonth("shippingMonthTillFilter");
            purchaseContractFilter = new WorkplaceFilter<>("purchaseContractFilter", contractFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);
            shipmentConditionFilter =
                    new WorkplaceFilter<>("shipmentConditionFilter", shipmentConditionConverter);
            transferStatusesFilter = new WorkplaceFilter<>("transferStatusesFilter", transferStatusesFilterConverter);
            businessOperationFilter = new WorkplaceFilter<>("businessOperationFilter",
                    businessOperationsFilterConverter);
            resourceOwnersFilter = new WorkplaceFilter<>("resourceOwnersFilter", counterpartiesFilterConverter);
            departurePointFilter = new WorkplaceFilter<>("departurePointFilter", routeNodeFilterConverter);
            headLossCalculatedFilter = WorkplaceFilter.ofBoolean("headLossCalculatedFilter");
            subsoilTractFilter = new WorkplaceFilter<>("subsoilTractFilter", subsoilTractFilterConverter);
            subsoilTractsIncludedFilter = WorkplaceFilter.ofBoolean("subsoilTractsIncludedFilter");
            marketFilter = new WorkplaceFilter<>("marketFilter", marketFilterConverter);
            paymentOrderStatusFilter = new WorkplaceFilter<>("paymentOrderStatusFilter",
                paymentOrderStatusFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            executiveFilter = new WorkplaceFilter<>("executiveFilter", stringFilterConverter);
        }

        private void setFiltersValues(AvailableCargoTypes availableCargoTypes) {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            planBatchType = workplaceSettings.getFilterValue(planBatchTypeFilter)
                    .orElse(null);
            cargoTypeClassification = getCargoTypeClassificationValue(availableCargoTypes.getValuesClassifications());
            cargoTypes = getCargoTypeValue(availableCargoTypes.getValuesByClassification(cargoTypeClassification),
                    cargoTypeClassification);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            producer = workplaceSettings.getFilterValue(producerFilter)
                    .orElse(null);
            salesPlace = workplaceSettings.getFilterValue(salesPlaceFilter)
                    .orElse(null);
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
            departurePoint = workplaceSettings.getFilterValue(departurePointFilter)
                    .orElse(null);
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
        }

        void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(planBatchTypeFilter, planBatchType);
            workplaceSettings.setFilterValue(cargoTypeClassificationFilter, cargoTypeClassification);
            workplaceSettings.setFilterValue(cargoTypesFilter, cargoTypes);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(producerFilter, producer);
            workplaceSettings.setFilterValue(salesPlaceFilter, salesPlace);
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
            workplaceSettings.setFilterValue(departurePointFilter, departurePoint);
            workplaceSettings.setFilterValue(headLossCalculatedFilter, headLossCalculated);
            workplaceSettings.setFilterValue(subsoilTractFilter, subsoilTract);
            workplaceSettings.setFilterValue(subsoilTractsIncludedFilter, subsoilTractsIncluded);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(paymentOrderStatusFilter, paymentOrderStatus);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(executiveFilter, executive);
            workplaceSettings.save();
        }

        public PlanBatchSearchCriteria toSearchCriteria() {
            PlanBatchSearchCriteria.PlanBatchSearchCriteriaBuilder builder = getSearchCriteriaBuilder()
                    .shippingPeriodType(shippingPeriodType)
                    .shippingPeriod(shippingPeriod)
                    .shippingMonthSince(shippingMonthSince)
                    .shippingMonthTill(shippingMonthTill)
                    .planBatchTypes(planBatchType == null
                            ? Collections.emptyList()
                            : List.of(planBatchType));

            return builder.build();
        }

        public PlanBatchSearchCriteria toSoldInfoSearchCriteria() {
            PlanBatchSearchCriteria.PlanBatchSearchCriteriaBuilder builder = getSearchCriteriaBuilder()
                    .planBatchTypes(planBatchType == null
                            ? List.of(PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION,
                                PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION)
                            : List.of(planBatchType));

            if (shippingPeriodType == ShippingPeriodType.MONTH) {
                builder.shippingPeriod(shippingPeriod);
            } else {
                builder.shippingMonthSince(shippingMonthSince)
                        .shippingMonthTill(shippingMonthTill);
            }

            return builder.build();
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
                    .producer(producer)
                    .salesPlace(salesPlace)
                    .enlargedDirectionNameTemplate(strip(enlargedDirectionNameTemplate))
                    .purchaseContract(purchaseContract)
                    .salesContract(salesContract)
                    .shipmentCondition(shipmentCondition)
                    .transferStatuses(transferStatuses)
                    .businessOperations(businessOperations)
                    .resourceOwnerIds(resourceOwnerIds)
                    .departurePoint(departurePoint)
                    .headLossCalculated(headLossCalculated)
                    .subsoilTract(subsoilTract)
                    .subsoilTractsIncluded(subsoilTractsIncluded)
                    .market(market)
                    .paymentOrderStatus(paymentOrderStatus)
                    .showDeleted(showDeleted)
                    .executive(strip(executive));
        }

        boolean isCargoTypeFilled() {
            return !CollectionUtils.isEmpty(cargoTypes);
        }

        boolean isPeriodMoreThanYear() {
            return shippingPeriodType == ShippingPeriodType.PERIOD
                    && ChronoUnit.MONTHS.between(shippingMonthSince, shippingMonthTill) > 11;
        }

        private CargoTypeClassification getCargoTypeClassificationValue(List<CargoTypeClassification> availableValues) {
            Optional<CargoTypeClassification> savedValue
                    = workplaceSettings.getFilterValue(cargoTypeClassificationFilter);

            if (savedValue.isPresent() && availableValues.contains(savedValue.get())) {
                return savedValue.get();
            }

            return availableValues.stream()
                    .findFirst()
                    .orElse(null);
        }

        private List<CargoType> getCargoTypeValue(List<CargoType> availableValues,
                                                  CargoTypeClassification classification) {
            Optional<Collection<CargoType>> savedValue = workplaceSettings.getFilterValue(cargoTypesFilter);

            if (savedValue.isPresent() && availableValues.containsAll(savedValue.get())) {
                return new ArrayList<>(savedValue.get());
            }

            return classification == CargoTypeClassification.PRODUCTS || availableValues.size() == 1
                    ? availableValues
                    : new ArrayList<>();
        }

        String validateFilters() {
            if (!isCargoTypeFilled()) {
                return "needChooseCargoType";
            }

            if (isPeriodMoreThanYear()) {
                return "shippingPeriodCannotBeMoreThanYear";
            }

            return null;
        }
    }
}
