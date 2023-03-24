package com.icicall.lukoil.superproject.web.components.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(TransshipmentActChooser.COMPONENT_TYPE)
public class TransshipmentActChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.transshipmentacts.TransshipmentActChooser";

    public TransshipmentActSearchCriteria getSearchCriteria() {
        return TransshipmentActSearchCriteria.builder()
                .number(getNumber())
                .operation(getOperation())
                .cargoType(getCargoType())
                .build();
    }

    public String getNumber() {
        return (String) getStateHelper().get(PropertyKeys.number);
    }

    public void setNumber(String number) {
        getStateHelper().put(PropertyKeys.number, number);
    }

    public Operation getOperation() {
        return (Operation) getStateHelper().get(PropertyKeys.operation);
    }

    public void setOperation(String template) {
        getStateHelper().put(PropertyKeys.operation, template);
    }

    public CargoType getCargoType() {
        return (CargoType) getStateHelper().get(PropertyKeys.cargoType);
    }

    public void setCargoType(String cargoType) {
        getStateHelper().put(PropertyKeys.cargoType, cargoType);
    }

    private enum PropertyKeys {
        number,
        operation,
        cargoType
    }
}
