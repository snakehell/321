package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementValidator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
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
    final TransportationOrderPlacementValidator orderPlacementValidator;

    String currentUsername;

    @Getter
    @Setter
    CargoType cargoType;

    @Getter
    @Setter
    YearMonth shippingPeriod;

    @Getter
    boolean creation;

    @Getter
    List<PlanBatchOrderPlacementDto> items;

    TransportationOrderPrintedForm printedForm;

    public boolean prepareToCreate(PlanBatchesManager.Filters filters) {
        this.creation = true;

        prepareFilters(filters);
        prepareItems();

        return true;
    }

    public boolean prepareToCorrect(PlanBatchesManager.Filters filters) {
        this.creation = false;

        prepareFilters(filters);
        prepareItems();

        return true;
    }

    private void prepareItems() {
        if (items == null) {
            items = new ArrayList<>();
        }

        var planBatches = orderPlacementQuery.perform(toSearchCriteria());

        Predicate<PlanBatchOrderPlacementDto> filterPredicate = pb -> isCreation()
                ? orderPlacementValidator.canBeCreated(pb)
                : orderPlacementValidator.canBeCorrected(pb, TransportationOrderType.MULTIPLE);

        var filteredItems = planBatches
                .stream()
                .filter(filterPredicate)
                .sorted(Comparator.comparing(PlanBatchOrderPlacementDto::getId, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        items.clear();
        items.addAll(filteredItems);
    }

    public void update() {
        prepareItems();
    }

    public void unloadTransportationOrders() {
        var errorMessage = orderPlacementValidator.validateEqualityFields(getSelectedPlanBatches());
        if (!StringUtils.isBlank(errorMessage)) {
            Toasts.showError(errorMessage);
            return;
        }

        var ids = getSelectedPlanBatches()
                .stream()
                .map(PlanBatchOrderPlacementDto::getId)
                .collect(Collectors.toList());

        var searchCriteria = PlanBatchSearchCriteria
                .builder()
                .ids(ids)
                .username(currentUsername)
                .build();

        var dtos = planBatchService.getAll(searchCriteria);

        printedForm = orderPlacementService.buildPrintedForm(dtos, TransportationOrderType.MULTIPLE);

        clickHiddenDownloadButton();

        closePopup();
    }

    private void clickHiddenDownloadButton() {
        String script = "document.getElementById('hiddenDownloadMultiplePlacementOrder').click()";
        Ajax.oncomplete(script);
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        orderPlacementExporter.downloadReport(printedForm);
    }

    private void prepareFilters(PlanBatchesManager.Filters filters) {
        this.currentUsername = filters.getUserName();
        this.cargoType = filters.getCargoType();
        this.shippingPeriod = filters.getShippingPeriod();
    }

    private List<PlanBatchOrderPlacementDto> getSelectedPlanBatches() {
        return items
                .stream()
                .filter(PlanBatchOrderPlacementDto::isSelected)
                .collect(Collectors.toList());
    }

    private void closePopup() {
        Ajax.oncomplete(
                "M.Modal.getInstance(document.getElementById('transportationOrderMultiplePlacementPopup')).close();"
        );
    }

    public String getTitleBundle() {
        return creation
                ? "selectTransportationOrdersToCreateOrders"
                : "selectTransportationOrdersToCorrectOrders";
    }

    private OrderPlacementSearchCriteria toSearchCriteria() {
        return OrderPlacementSearchCriteria.builder()
                .username(currentUsername)
                .cargoType(cargoType)
                .shippingPeriod(shippingPeriod)
                .build();
    }
}
