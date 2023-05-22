package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementEditor implements EditorController<TransshipmentActDto> {
    final TransshipmentActService transshipmentActService;
    final ShipmentConditionService shipmentConditionService;
    final OilTypeService oilTypeService;
    final UomService uomService;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final ResourceBundle applicationBundle;

    @Getter
    TransshipmentActDto transshipmentAct;

    @Getter
    String transshipmentActName;

    @Getter
    List<ShipmentConditionDto> shipmentConditions;

    @Getter
    List<OilTypeDto> oilTypes;

    @Getter
    @Setter
    BigDecimal volumeTon;
    @Getter
    @Setter
    BigDecimal volumeTonGross;
    @Getter
    @Setter
    BigDecimal volumeTonAstm;
    @Getter
    @Setter
    BigDecimal volumeBarrels;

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
        fillVolumes();
    }

    @Override
    public void save() {
        saveVolumes();
        ensureMaterialTechnicalResource();
        transshipmentActService.save(transshipmentAct);
    }

    private void saveVolumes() {
        transshipmentAct.getAmounts().clear();

        if (volumeTon != null) {
            UomDto uom = uomService.getByCode(Uom.TON);
            transshipmentAct.getAmounts().add(AmountDto.builder()
                    .value(volumeTon)
                    .uom(uom)
                    .build());
        }

        if (volumeTonGross != null) {
            UomDto uom = uomService.getByCode(Uom.TON_GROSS);
            transshipmentAct.getAmounts().add(AmountDto.builder()
                    .value(volumeTonGross)
                    .uom(uom)
                    .build());
        }

        if (volumeTonAstm != null) {
            UomDto uom = uomService.getByCode(Uom.TON_ASTM);
            transshipmentAct.getAmounts().add(AmountDto.builder()
                    .value(volumeTonAstm)
                    .uom(uom)
                    .build());
        }

        if (volumeBarrels != null) {
            UomDto uom = uomService.getByCode(Uom.BARREL);
            transshipmentAct.getAmounts().add(AmountDto.builder()
                    .value(volumeBarrels)
                    .uom(uom)
                    .build());
        }
    }

    private void ensureMaterialTechnicalResource() {
        if (transshipmentAct.getCargoType() == CargoType.OIL) {
            transshipmentAct.setMaterial(mtrNodeService.getByCode(KsssCodeConstants.MaterialTechnicalResources.OIL));
        }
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

    private void fillVolumes() {
        volumeTon = findAmount(transshipmentAct.getAmounts(), Uom.TON, BigDecimal.ZERO);
        volumeTonGross = findAmount(transshipmentAct.getAmounts(), Uom.TON_GROSS, null);
        volumeTonAstm = findAmount(transshipmentAct.getAmounts(), Uom.TON_ASTM, null);
        volumeBarrels = findAmount(transshipmentAct.getAmounts(), Uom.BARREL, null);
    }

    private BigDecimal findAmount(Collection<AmountDto> amounts, String uomCode, BigDecimal defaultValue) {
        return amounts.stream()
                .filter(amount -> Objects.equals(uomCode, amount.getUom().getCode()))
                .findFirst()
                .map(AmountDto::getValue)
                .orElse(defaultValue);
    }

    public BigDecimal getPositionVolume(TransshipmentActPositionDto position) {
        return findAmount(position.getAmounts(), Uom.TON, null);
    }

    public TransshipmentActPositionDto createPosition() {
        return TransshipmentActPositionDto.builder()
                .transshipmentAct(transshipmentAct)
                .build();
    }

    public void removePosition(TransshipmentActPositionDto position) {
        position.setDeleted(true);
    }
}
