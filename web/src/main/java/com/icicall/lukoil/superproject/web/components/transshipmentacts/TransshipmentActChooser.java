package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TransshipmentActChooser.COMPONENT_TYPE)
public class TransshipmentActChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.transshipmentacts.TransshipmentActChooser";

    public TransshipmentActSearchCriteria getSearchCriteria(@NotBlank String username) {
        return TransshipmentActSearchCriteria.builder()
                .number(strip(getNumber()))
                .cargoType(getCargoType())
                .dateSince(getChosenDateSince())
                .dateTill(getChosenDateTill())
                .actTypeId(extractField(getChosenActType(), TransshipmentActTypeDto::getId))
                .shipmentConditionId(extractField(getChosenShipmentCondition(), ShipmentConditionDto::getId))
                .materialId(extractField(getMaterialTechnicalResource(), MaterialTechnicalResourceNodeDto::getId))
                .username(username)
                .restricted(isRestricted())
                .onlyActive(isOnlyActive())
                .build();
    }

    public String getNumber() {
        return (String) getStateHelper().get(PropertyKeys.number);
    }

    public void setNumber(String number) {
        getStateHelper().put(PropertyKeys.number, number);
    }

    public CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    public void setCargoType(CargoType cargoType) {
        getStateHelper().put(PropertyKeys.cargoType, cargoType);
    }

    public LocalDate getChosenDateSince() {
        LocalDate dateSince = (LocalDate) getStateHelper().get(PropertyKeys.chosenDateSince);

        return dateSince == null
                ? getDateSince()
                : dateSince;
    }

    public void setChosenDateSince(LocalDate dateSince) {
        getStateHelper().put(PropertyKeys.chosenDateSince, dateSince);
    }

    private LocalDate getDateSince() {
        return (LocalDate) getStateHelper().eval(PropertyKeys.dateSince);
    }

    public LocalDate getChosenDateTill() {
        LocalDate dateTill = (LocalDate) getStateHelper().get(PropertyKeys.chosenDateTill);

        return dateTill == null
                ? getDateTill()
                : dateTill;
    }

    public void setChosenDateTill(LocalDate dateTill) {
        getStateHelper().put(PropertyKeys.chosenDateTill, dateTill);
    }

    private LocalDate getDateTill() {
        return (LocalDate) getStateHelper().eval(PropertyKeys.dateTill);
    }

    public TransshipmentActTypeDto getChosenActType() {
        if (getAvailableActTypes() != null && getAvailableActTypes().size() == 1) {
            return getAvailableActTypes().get(0);
        }
        return (TransshipmentActTypeDto) getStateHelper().get(PropertyKeys.chosenActType);
    }

    public void setChosenActType(TransshipmentActTypeDto chosenActType) {
        getStateHelper().put(PropertyKeys.chosenActType, chosenActType);
    }

    @SuppressWarnings("unchecked")
    private List<TransshipmentActTypeDto> getAvailableActTypes() {
        return (List<TransshipmentActTypeDto>) getStateHelper().eval(PropertyKeys.availableActTypes);
    }

    public ShipmentConditionDto getChosenShipmentCondition() {
        ShipmentConditionDto shipmentCondition = getShipmentCondition();

        if (shipmentCondition != null) {
            return shipmentCondition;
        }
        return (ShipmentConditionDto) getStateHelper().get(PropertyKeys.chosenShipmentCondition);
    }

    public void setChosenShipmentCondition(ShipmentConditionDto shipmentCondition) {
        getStateHelper().put(PropertyKeys.chosenShipmentCondition, shipmentCondition);
    }

    private ShipmentConditionDto getShipmentCondition() {
        return (ShipmentConditionDto) getStateHelper().eval(PropertyKeys.shipmentCondition);
    }

    private MaterialTechnicalResourceNodeDto getMaterialTechnicalResource() {
        return (MaterialTechnicalResourceNodeDto) getStateHelper().eval(PropertyKeys.materialTechnicalResource);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private boolean isOnlyActive() {
        return (boolean) getAttributes().get("onlyActive");
    }

    private enum PropertyKeys {
        number,
        cargoType,
        chosenDateSince,
        dateSince,
        chosenDateTill,
        dateTill,
        chosenActType,
        availableActTypes,
        chosenShipmentCondition,
        shipmentCondition,
        materialTechnicalResource
    }
}
