package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorders.TransportationOrderBuilder;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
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
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPlacementValidator;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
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
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderService transportationOrderService;
    final TransportationOrderBuilder transportationOrderBuilder;
    final TransportationOrderExcelExporter transportationOrderExporter;
    final TransportationOrderPlacementValidator transportationOrderPlacementValidator;
    final PlanBatchCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;
    final ResourceBundle transportationOrderPlacementBundle;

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

        var validateResult = transportationOrderPlacementValidator.validateOrderCreationRequest(selectedItems);

        if (StringUtils.hasText(validateResult)) {
            Arrays.stream(validateResult.split("\n")).forEach(Toasts::showError);
            return;
        }

        prepareReport(selectedItems);

        clickHiddenDownloadTransportationOrderReportButton();
    }

    private void clickHiddenDownloadTransportationOrderReportButton() {
        String query = "document.getElementById('hiddenDownloadTransportationOrderReportButton').click()";
        Ajax.oncomplete(query);
    }


    public void generateOrderCorrectionExcel() {
        List<PlanBatchDto> selectedItems = getSelectedItems();

        var validateResult = transportationOrderPlacementValidator.validateOrderCorrectionRequest(selectedItems);

        if (StringUtils.hasText(validateResult)) {
            Arrays.stream(validateResult.split("\n")).forEach(Toasts::showError);
            return;
        }

        prepareReport(selectedItems);

        clickHiddenDownloadTransportationOrderReportButton();
    }

    private void prepareReport(List<PlanBatchDto> planBatches) {
        var holders = planBatches.stream()
                .map(pb -> TransportationOrderPrintedFormHolder.of(
                        pb,
                        planBatchService.getLastLinkedTransportationOrder(pb.getId()))
                )
                .collect(Collectors.toList());

        holders.forEach(holder -> {
            var builtTransportationOrder =
                    transportationOrderBuilder.buildTransportationOrder(holder.getPlanBatch());
            holder.setTransportationOrder(builtTransportationOrder);
            transportationOrderService.save(builtTransportationOrder);
        });

        var printedFormBuilder = new TransportationOrderPrintedFormBuilder(holders, transportationOrderPlacementBundle);
        printedForm = printedFormBuilder.generatePrintedForm();
    }

    public void prepareReport() throws IOException {
        transportationOrderExporter.downloadReport(printedForm);
    }

    private List<PlanBatchDto> getSelectedItems() {
        var itemIds = items.stream()
                .filter(PlanBatchReportDto::isSelected)
                .map(PlanBatchReportDto::getId)
                .collect(Collectors.toList());

        var searchCriteria = PlanBatchSearchCriteria.builder()
                .ids(itemIds)
                .build();

        return planBatchService.getAll(searchCriteria);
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
                    .filter(c -> c.equals(CargoType.OIL_PRODUCT))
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
