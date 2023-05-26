package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorders.TransportationOrderReportService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm.TransportationOrderPrintedFormItem;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormBuilder;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedFormHolder;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderService transportationOrderService;
    final TransportationOrderReportService transportationOrderReportService;
    final TransportationOrderExcelExporter transportationOrderExporter;
    final PlanBatchCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;

    TransportationOrderPrintedForm printedForm;

    @Getter
    final Filters filters;

    @Getter
    List<PlanBatchReportDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @PostConstruct
    private void init() {
        if (filters.isFilledCorrectly()) {
            items = planBatchService.getReports(filters.toSearchCriteria());
        }
    }

    public void update() {
        if (!filters.isFilledCorrectly()) {
            Toasts.showError(messagesBundle.getString("needChooseCargoType"));
            return;
        }

        items = planBatchService.getReports(filters.toSearchCriteria());
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(PlanBatchReportDto::isSelected);
    }

    public PlanBatchDto get(Integer id) {
        return planBatchService.get(id);
    }

    public PlanBatchDto copy(Integer id) {
        return copyStrategy.copy(planBatchService.get(id));
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
    }

    public void generateOrderExcel() {
        List<PlanBatchDto> selectedItems = getSelectedItems();

        if (!validateOrderGenerationRequest(selectedItems)) {
            return;
        }

        downloadReport(selectedItems);

        clickHiddenDownloadTransportationOrderReportButton();
    }

    private void clickHiddenDownloadTransportationOrderReportButton() {
        String query = "document.getElementById('hiddenDownloadTransportationOrderReportButton').click()";
        Ajax.oncomplete(query);
    }

    private boolean validateOrderGenerationRequest(List<PlanBatchDto> planBatches) {
        var withTransportationOrder = planBatches.stream()
                .filter(pb -> pb.getTransportationOrder() != null)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        if (planBatches.size() > 1) {
            if (StringUtils.hasText(withTransportationOrder)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesAlreadyHaveOrders"), withTransportationOrder);
                Toasts.showError(errorMessage);
                return false;
            }

            var planBatchWithExportMarket = planBatches.stream()
                    .filter(pb -> pb.getMarket() == Market.EXPORT)
                    .map(PlanBatchDto::getId)
                    .sorted(Comparator.naturalOrder())
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));

            if (StringUtils.hasText(planBatchWithExportMarket)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveExportMarket"), planBatchWithExportMarket);
                Toasts.showError(errorMessage);
                return false;
            }

            var cargoType = planBatches.stream()
                    .filter(pb -> pb.getCargoType() != CargoType.OIL_PRODUCT)
                    .map(PlanBatchDto::getId)
                    .sorted(Comparator.naturalOrder())
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));

            if (StringUtils.hasText(cargoType)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesAreNotOilProduct"), cargoType);
                Toasts.showError(errorMessage);
                return false;
            }

            var planBatch = planBatches.get(0);
            Predicate<PlanBatchDto> equalityFields = pb -> !pb.getConsignee().equals(planBatch.getConsignee())
                    || !pb.getTransportationTariffPayer().equals(planBatch.getTransportationTariffPayer())
                    || pb.isHeadLossCalculated() != planBatch.isHeadLossCalculated();
            var differentData = planBatches.stream()
                    .filter(pb -> !pb.equals(planBatch))
                    .filter(equalityFields)
                    .findAny();

            if (differentData.isPresent()) {
                String errorMessage = messagesBundle.getString("selectedPlanBatchesHaveDifferentFields");
                Toasts.showError(errorMessage);
                return false;
            }
        }

        if (StringUtils.hasText(withTransportationOrder)) {
            String errorMessage = String.format(
                    messagesBundle.getString("selectedPlanBatchAlreadyHasOrder"), withTransportationOrder);
            Toasts.showError(errorMessage);
            return false;
        }

        return true;
    }

    public void generateOrderCorrectionExcel() {
        List<PlanBatchDto> selectedItems = getSelectedItems();

        if (!validateOrderCorrectionGenerationRequest(selectedItems)) {
            return;
        }

        downloadReport(selectedItems);

        clickHiddenDownloadTransportationOrderReportButton();
    }

    private boolean validateOrderCorrectionGenerationRequest(List<PlanBatchDto> planBatches) {
        var withoutTransportationOrder = planBatches.stream()
                .filter(pb -> pb.getTransportationOrder() == null)
                .map(PlanBatchDto::getId)
                .sorted(Comparator.naturalOrder())
                .map(String::valueOf)
                .collect(Collectors.joining(", "));

        if (planBatches.size() > 1) {
            if (StringUtils.hasText(withoutTransportationOrder)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesDoNotHaveOrders"), withoutTransportationOrder);
                Toasts.showError(errorMessage);
                return false;
            }

            var planBatchWithExportMarket = planBatches.stream()
                    .filter(pb -> pb.getMarket() == Market.EXPORT)
                    .map(PlanBatchDto::getId)
                    .sorted(Comparator.naturalOrder())
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));

            if (StringUtils.hasText(planBatchWithExportMarket)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesHaveExportMarket"), planBatchWithExportMarket);
                Toasts.showError(errorMessage);
                return false;
            }

            var cargoType = planBatches.stream()
                    .filter(pb -> pb.getCargoType() != CargoType.OIL_PRODUCT)
                    .map(PlanBatchDto::getId)
                    .sorted(Comparator.naturalOrder())
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));

            if (StringUtils.hasText(cargoType)) {
                String errorMessage = String.format(
                        messagesBundle.getString("selectedPlanBatchesAreNotOilProduct"), cargoType);
                Toasts.showError(errorMessage);
                return false;
            }

            var planBatch = planBatches.get(0);
            Predicate<PlanBatchDto> equalityFields = pb -> !pb.getConsignee().equals(planBatch.getConsignee())
                    || !pb.getTransportationTariffPayer().equals(planBatch.getTransportationTariffPayer())
                    || pb.isHeadLossCalculated() != planBatch.isHeadLossCalculated();
            var differentData = planBatches.stream()
                    .filter(pb -> !pb.equals(planBatch))
                    .filter(equalityFields)
                    .findAny();

            if (differentData.isPresent()) {
                String errorMessage = messagesBundle.getString("selectedPlanBatchesHaveDifferentFields");
                Toasts.showError(errorMessage);
                return false;
            }
        }

        if (StringUtils.hasText(withoutTransportationOrder)) {
            String errorMessage = String.format(
                    messagesBundle.getString("selectedPlanBatchDoesNotHasOrder"), withoutTransportationOrder);
            Toasts.showError(errorMessage);
            return false;
        }

        return true;
    }

    private void downloadReport(List<PlanBatchDto> planBatches) {
        var holders = planBatches.stream()
                .map(TransportationOrderPrintedFormHolder::of)
                .collect(Collectors.toList());

        holders.forEach(holder -> {
            var builtTransportationOrder =
                    transportationOrderReportService.buildTransportationOrder(holder.getPlanBatch());
            holder.setTransportationOrder(builtTransportationOrder);
            transportationOrderService.save(builtTransportationOrder);
        });

        printedForm = new TransportationOrderPrintedFormBuilder(holders).generatePrintedForm();

        printedForm.getItems()
                .sort(Comparator.comparing(TransportationOrderPrintedFormItem::getMaterial, Comparator.naturalOrder()));
    }

    public void downloadReport() throws IOException {
        transportationOrderExporter.downloadReport(printedForm);
    }

    private List<PlanBatchDto> getSelectedItems() {
        return items.stream()
                .filter(PlanBatchReportDto::isSelected)
                .map(PlanBatchReportDto::getId)
                .map(planBatchService::get)
                .collect(Collectors.toList());
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String userName;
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

        public Filters(User currentUser, AvailableCargoTypes availableCargoTypes) {
            this.userName = currentUser.getUsername();

            this.cargoType = availableCargoTypes.getValues()
                    .stream()
                    .findFirst()
                    .orElse(null);

            shippingPeriod = YearMonth.now();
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
