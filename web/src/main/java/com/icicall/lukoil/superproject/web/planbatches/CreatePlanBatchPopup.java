package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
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
import java.time.LocalDate;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreatePlanBatchPopup implements Serializable {
    final ShipmentConditionService shipmentConditionService;
    final CounterpartyService counterpartyService;
    final AvailablePlanBatchTypes availablePlanBatchTypes;

    @Getter
    @Setter
    PlanBatchType planBatchType;

    @Getter
    List<PlanBatchType> planBatchTypes;

    @PostConstruct
    private void init() {
        planBatchTypes = availablePlanBatchTypes.getValues();
    }

    public boolean prepare() {
        planBatchType = null;
        return true;
    }

    public PlanBatchDto createPlanBatch() {
        Ajax.oncomplete("M.Modal.getInstance(document.getElementById('createPlanBatchPopup')).close();");

        ShipmentConditionDto shipmentCondition =
                shipmentConditionService.getByCode(KsssCodeConstants.ShipmentCondition.PIPE);

        CounterpartyDto consignor =
                counterpartyService.getByCode(KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE);

        return PlanBatchDto.builder()
                .creationDate(LocalDate.now())
                .planBatchType(planBatchType)
                .cargoType(buildCargoType(planBatchType))
                .shipmentCondition(shipmentCondition)
                .consignor(consignor)
                .build();
    }

    private CargoType buildCargoType(PlanBatchType planBatchType) {
        switch (planBatchType) {
            case OIL_PRODUCTS:
                return CargoType.OIL_PRODUCT;

            case COMMISSION_OIL_WITH_TRANSPORTATION:

            case COMMISSION_OIL_WITHOUT_TRANSPORTATION:

            case AGENT_OIL:
                return CargoType.OIL;

            default:
                return null;
        }
    }
}
