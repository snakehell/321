package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.DocumentType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementEditor implements EditorController<CargoMovementDto> {
    final ShipmentConditionService shipmentConditionService;
    final OilTypeService oilTypeService;
    final ResourceBundle applicationBundle;

    @Getter
    CargoMovementDto cargoMovement;

    @Getter
    String cargoMovementActName;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @Getter
    List<OilTypeDto> oilTypes;

    @PostConstruct
    private void init() {
        shipmentConditions = shipmentConditionService.getAll();
        shipmentConditions.sort(Comparator.comparing(ShipmentConditionDto::getName));

        oilTypes = oilTypeService.getAll(OilTypeSearchCriteria.builder()
                .build());
    }

    @Override
    public void prepare(CargoMovementDto cargoMovement) {
        this.cargoMovement = cargoMovement;
        setCargoMovementActName();
    }

    @Override
    public void save() {

    }

    private void setCargoMovementActName() {
        if (cargoMovement == null) {
            return;
        }

        if (cargoMovement.getShipmentCondition() != null
                && cargoMovement.getShipmentCondition().isSea()
                && cargoMovement.getDocumentType() == DocumentType.DISPATCH) {

            cargoMovementActName = applicationBundle.getString("billOfLading");
            return;
        }

        cargoMovementActName = cargoMovement.getDocumentType() == DocumentType.RECEIPT
                ? applicationBundle.getString("acceptanceAct")
                : applicationBundle.getString("shipmentAct");
    }

    public void addPlanBatch() {
        PlanBatchDto planBatch = PlanBatchDto.builder()
                .build();

        cargoMovement.getPlanBatches()
                .add(planBatch);
    }

    public void removePlanBatch(PlanBatchDto planBatch) {
        cargoMovement.getPlanBatches()
                .remove(planBatch);
    }
}
