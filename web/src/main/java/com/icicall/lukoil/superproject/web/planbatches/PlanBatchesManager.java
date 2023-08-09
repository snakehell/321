package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.PlanBatchTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ShipmentConditionConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.SupplyDirectionConverter;
import com.icicall.lukoil.superproject.web.converters.TransferStatusFilterConverter;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.StringJoiner;
import java.util.stream.Collectors;

import static java.lang.String.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final PlanBatchCopyStrategy copyStrategy;
    final PlanBatchOrderModifyDeterminer modifyDeterminer;
    final ResourceBundle messagesBundle;
    final ResourceBundle applicationBundle;

    @Getter
    final Filters filters;

    @Getter
    List<PlanBatchReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @Getter
    List<PlanBatchReportDto> modifiedPlanBatches = Collections.emptyList();

    @PostConstruct
    private void init() {
        if (filters.isFilledCorrectly()) {
            items = planBatchService.getReports(filters.toSearchCriteria());
            fillModifiedPlanBatches();
        }
    }

    public void update() {
        if (!filters.isFilledCorrectly()) {
            Toasts.showError(messagesBundle.getString("needChooseCargoType"));
            return;
        }

        items = planBatchService.getReports(filters.toSearchCriteria());
        fillModifiedPlanBatches();
        filters.save();
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(PlanBatchReportDto::isSelected);
    }

    public void fillModifiedPlanBatches() {
        modifiedPlanBatches = items.stream()
                .filter(modifyDeterminer::isModified)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public PlanBatchDto getAndOpenTransportDocumentsTab(Integer id) {
        clickHiddenRedirectOnTransportDocumentsTabButton();
        return planBatchService.get(id);
    }

    public void clickHiddenRedirectOnTransportDocumentsTabButton() {
        String clickRedirectButton = "document.getElementsByClassName('transportDocumentsTabLink')[0].click()";
        Ajax.oncomplete(clickRedirectButton);
    }

    public PlanBatchDto get(Integer id) {
        clickHiddenRedirectOnGeneralInfoTabButton();
        return planBatchService.get(id);
    }

    public void clickHiddenRedirectOnGeneralInfoTabButton() {
        String clickRedirectButton = "document.getElementsByClassName('generalInfoTabLink')[0].click()";
        Ajax.oncomplete(clickRedirectButton);
    }

    public PlanBatchDto copy(Integer id) {
        return copyStrategy.copy(planBatchService.get(id));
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

    public String getLabelForTransportationOrderHyperlink(PlanBatchReportDto planBatch) {
        TransportationOrderDto lastUnloadedOrder = planBatch.getLastUnloadedOrder();

        if (lastUnloadedOrder != null
                && lastUnloadedOrder.getTransportationOrderType() == TransportationOrderType.MULTIPLE) {
            return lastUnloadedOrder.getNumber();
        }

        if (canBeOrderCreated(planBatch) || canBeOrderCorrected(planBatch)) {
            StringJoiner hyperlinkLabelJoiner = new StringJoiner(System.lineSeparator());

            if (lastUnloadedOrder == null) {
                return applicationBundle.getString("createOrder");
            } else if (lastUnloadedOrder.getChangeNumber() == 0) {
                hyperlinkLabelJoiner.add(lastUnloadedOrder.getNumber());
            } else {
                hyperlinkLabelJoiner.add(format("%s (изм. %s)",
                        lastUnloadedOrder.getNumber(), lastUnloadedOrder.getChangeNumber()));
            }

            if (modifiedPlanBatches.contains(planBatch)) {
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

        return isCorrespondsType(planBatchReport);
    }

    private boolean canBeOrderCorrected(PlanBatchReportDto planBatchReport) {
        var lastPlacedOrder = planBatchReport.getLastUnloadedOrder();

        if (lastPlacedOrder == null) {
            return false;
        }

        var correspondsType = isCorrespondsType(planBatchReport);

        return correspondsType && TransportationOrderType.SINGLE.equals(lastPlacedOrder.getTransportationOrderType());
    }

    private boolean isCorrespondsType(PlanBatchReportDto planBatchReport) {
        List<PlanBatchType> validTypes = List.of(
                PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION,
                PlanBatchType.AGENT_OIL,
                PlanBatchType.OIL_PRODUCTS
        );

        return validTypes.contains(planBatchReport.getPlanBatchType());
    }

    public boolean isModified(PlanBatchReportDto planBatch) {
        return modifiedPlanBatches.contains(planBatch);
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
        WorkplaceFilter<CargoType> cargoTypeFilter;
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<OilTypeDto> oilTypeFilter;
        WorkplaceFilter<CounterpartyDto> producerFilter;
        WorkplaceFilter<SupplyDirectionDto> supplyDirectionFilter;
        WorkplaceFilter<YearMonth> shippingPeriodFilter;
        WorkplaceFilter<ContractDto> purchaseContractFilter;
        WorkplaceFilter<ContractDto> salesContractFilter;
        WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        WorkplaceFilter<TransferStatus> transferStatusFilter;

        final String userId;
        final String userName;
        String template;
        PlanBatchType planBatchType;
        CargoType cargoType;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto producer;
        SupplyDirectionDto supplyDirection;
        YearMonth shippingPeriod;
        ContractDto purchaseContract;
        ContractDto salesContract;
        ShipmentConditionDto shipmentCondition;
        TransferStatus transferStatus;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       AvailableCargoTypes availableCargoTypes,
                       StringFilterConverter stringFilterConverter,
                       PlanBatchTypeFilterConverter planBatchTypeFilterConverter,
                       CargoTypeFilterConverter cargoTypeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       SupplyDirectionConverter supplyDirectionConverter,
                       ContractFilterConverter contractFilterConverter,
                       ShipmentConditionConverter shipmentConditionConverter,
                       TransferStatusFilterConverter transferStatusFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.userId = currentUser.getId();
            this.userName = currentUser.getUsername();

            createFilters(stringFilterConverter,
                    planBatchTypeFilterConverter,
                    cargoTypeFilterConverter,
                    mtrNodeFilterConverter,
                    oilTypeFilterConverter,
                    counterpartyFilterConverter,
                    supplyDirectionConverter,
                    contractFilterConverter,
                    shipmentConditionConverter,
                    transferStatusFilterConverter);

            setFiltersValues(availableCargoTypes);
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   PlanBatchTypeFilterConverter planBatchTypeFilterConverter,
                                   CargoTypeFilterConverter cargoTypeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   OilTypeFilterConverter oilTypeFilterConverter,
                                   CounterpartyFilterConverter counterpartyFilterConverter,
                                   SupplyDirectionConverter supplyDirectionConverter,
                                   ContractFilterConverter contractFilterConverter,
                                   ShipmentConditionConverter shipmentConditionConverter,
                                   TransferStatusFilterConverter transferStatusFilterConverter) {

            templateFilter = new WorkplaceFilter<>("templateFilter", stringFilterConverter);
            planBatchTypeFilter = new WorkplaceFilter<>("planBatchTypeFilter", planBatchTypeFilterConverter);
            cargoTypeFilter = new WorkplaceFilter<>("cargoTypeFilter", cargoTypeFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            producerFilter = new WorkplaceFilter<>("producerFilter", counterpartyFilterConverter);
            supplyDirectionFilter = new WorkplaceFilter<>("supplyDirectionFilter", supplyDirectionConverter);
            shippingPeriodFilter = WorkplaceFilter.ofYearMonth("shippingPeriodFilter");
            purchaseContractFilter = new WorkplaceFilter<>("purchaseContractFilter", contractFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);
            shipmentConditionFilter =
                    new WorkplaceFilter<>("shipmentConditionFilter", shipmentConditionConverter);
            transferStatusFilter = new WorkplaceFilter<>("transferStatusFilter", transferStatusFilterConverter);
        }

        private void setFiltersValues(AvailableCargoTypes availableCargoTypes) {
            template = workplaceSettings.getFilterValue(templateFilter)
                    .orElse(null);
            planBatchType = workplaceSettings.getFilterValue(planBatchTypeFilter)
                    .orElse(null);

            CargoType cargoTypeDefaultValue = availableCargoTypes.getValues()
                    .stream()
                    .findFirst()
                    .orElse(null);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(cargoTypeDefaultValue);

            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            producer = workplaceSettings.getFilterValue(producerFilter)
                    .orElse(null);
            supplyDirection = workplaceSettings.getFilterValue(supplyDirectionFilter)
                    .orElse(null);
            shippingPeriod = workplaceSettings.getFilterValue(shippingPeriodFilter)
                    .orElse(YearMonth.now());
            purchaseContract = workplaceSettings.getFilterValue(purchaseContractFilter)
                    .orElse(null);
            salesContract = workplaceSettings.getFilterValue(salesContractFilter)
                    .orElse(null);
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            transferStatus = workplaceSettings.getFilterValue(transferStatusFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(templateFilter, template);
            workplaceSettings.setFilterValue(planBatchTypeFilter, planBatchType);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(producerFilter, producer);
            workplaceSettings.setFilterValue(supplyDirectionFilter, supplyDirection);
            workplaceSettings.setFilterValue(shippingPeriodFilter, shippingPeriod);
            workplaceSettings.setFilterValue(purchaseContractFilter, purchaseContract);
            workplaceSettings.setFilterValue(salesContractFilter, salesContract);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(transferStatusFilter, transferStatus);
            workplaceSettings.save();
        }

        public PlanBatchSearchCriteria toSearchCriteria() {
            return PlanBatchSearchCriteria.builder()
                    .username(userName)
                    .template(template)
                    .planBatchType(planBatchType)
                    .cargoType(cargoType)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .producer(producer)
                    .supplyDirection(supplyDirection)
                    .shippingPeriod(shippingPeriod)
                    .purchaseContract(purchaseContract)
                    .salesContract(salesContract)
                    .shipmentCondition(shipmentCondition)
                    .build();
        }

        boolean isFilledCorrectly() {
            return cargoType != null;
        }
    }
}
