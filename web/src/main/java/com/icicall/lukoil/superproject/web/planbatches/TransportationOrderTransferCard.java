package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderTransferCard implements Serializable {

    final ResourceBundle messagesBundle;
    final TransportationOrderService transportationOrderService;
    @Getter
    PlanBatchReportDto previousPlanBatch;
    @Getter
    String transportationOrderNumber;
    @Getter
    @Setter
    PlanBatchDto chosenPlanBatch;
    @Getter
    List<PlanBatchType> planBatchTypes = new ArrayList<>();

    public boolean prepare(PlanBatchReportDto planBatch) {
        chosenPlanBatch = null;
        previousPlanBatch = planBatch;

        transportationOrderNumber = planBatch.getLastUnloadedOrder().getNumber();

        fillPlanBatchTypes();
        return true;
    }

    public void transfer() {
        val result = transportationOrderService.transferTransportationOrder(
                previousPlanBatch.getId(), chosenPlanBatch.getId());

        if (result.hasMessages()) {
            ToastAssistant.showError(result.getMessage(messagesBundle, LINE_BREAK));
        }
    }

    public void validate() {
        if (!previousPlanBatch.getShippingPeriod().equals(chosenPlanBatch.getShippingPeriod())) {
            ToastAssistant.showError(
                    messagesBundle.getString("planBatchesShippingPeriodShouldBeEqual"));
            Faces.validationFailed();
        }
    }

    private void fillPlanBatchTypes() {
        val cargoType = previousPlanBatch.getCargoType();

        if (cargoType == CargoType.OIL) {
            planBatchTypes = List.of(PlanBatchType.AGENT_OIL, PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION);
        } else if (cargoType == CargoType.OIL_PRODUCT) {
            planBatchTypes = List.of(PlanBatchType.OIL_PRODUCTS, PlanBatchType.AGENT_OIL_PRODUCTS);
        }
    }
}
