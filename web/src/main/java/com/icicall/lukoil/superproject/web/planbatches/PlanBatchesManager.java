package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransferStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.UnloadType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPlacementExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.transportationorders.TransportationOrderPrintedForm;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementService;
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
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchesManager implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderPlacementService placementService;
    final TransportationOrderPlacementExcelExporter transportationOrderExporter;
    final PlanBatchCopyStrategy copyStrategy;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<PlanBatchReportDto> items;

    @Getter
    TransportationOrderPrintedForm printedForm;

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

    public void prepareToPlaceOrder(PlanBatchDto planBatch) {
        printedForm = placementService.buildPrintedForm(List.of(planBatch), UnloadType.SINGLE);

        clickHiddenDownloadButton();
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        transportationOrderExporter.downloadReport(printedForm);
    }

    private void clickHiddenDownloadButton() {
        String script = "document.getElementById('hiddenDownloadPlaceOrder').click()";
        Ajax.oncomplete(script);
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
                    .filter(CargoType.OIL_PRODUCT::equals)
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
