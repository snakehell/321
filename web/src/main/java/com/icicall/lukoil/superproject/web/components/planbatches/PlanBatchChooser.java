package com.icicall.lukoil.superproject.web.components.planbatches;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(PlanBatchChooser.COMPONENT_TYPE)
public class PlanBatchChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.planbatches.PlanBatchChooser";

    public PlanBatchSearchCriteria getSearchCriteria() {
        return PlanBatchSearchCriteria.builder()
                .number(getNumber())
                .cargoType(getCargoType())
                .build();
    }

    public String getNumber() {
        return (String) getStateHelper().get(PropertyKeys.number);
    }

    public void setNumber(String number) {
        getStateHelper().put(PropertyKeys.number, number);
    }

    public CargoType getCargoType() {
        return (CargoType) getStateHelper().get(PropertyKeys.cargoType);
    }

    public void setCargoType(CargoType cargoType) {
        getStateHelper().put(PropertyKeys.cargoType, cargoType);
    }

    private enum PropertyKeys {
        number,
        cargoType
    }
}
