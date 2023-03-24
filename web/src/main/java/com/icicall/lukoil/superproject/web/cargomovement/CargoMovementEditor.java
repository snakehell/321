package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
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
public class CargoMovementEditor implements EditorController<TransshipmentActDto> {
    final ShipmentConditionService shipmentConditionService;
    final OilTypeService oilTypeService;
    final ResourceBundle applicationBundle;

    @Getter
    TransshipmentActDto transshipmentAct;

    @Getter
    String transshipmentActName;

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
    public void prepare(TransshipmentActDto transshipmentAct) {
        this.transshipmentAct = transshipmentAct;
        setTransshipmentActName();
    }

    @Override
    public void save() {

    }

    private void setTransshipmentActName() {
        if (transshipmentAct == null) {
            return;
        }

        if (transshipmentAct.getShipmentCondition() != null
                && transshipmentAct.getShipmentCondition().isSea()
                && transshipmentAct.getOperation() == Operation.DISPATCH) {

            transshipmentActName = applicationBundle.getString("billOfLading");
            return;
        }

        transshipmentActName = transshipmentAct.getOperation() == Operation.RECEIPT
                ? applicationBundle.getString("acceptanceAct")
                : applicationBundle.getString("shipmentAct");
    }

    public TransshipmentActPositionDto createPosition() {
        return TransshipmentActPositionDto.builder()
                .transshipmentAct(transshipmentAct)
                .build();
    }

    public void removePosition(TransshipmentActPositionDto position) {
        transshipmentAct.getPositions()
                .remove(position);
    }
}
