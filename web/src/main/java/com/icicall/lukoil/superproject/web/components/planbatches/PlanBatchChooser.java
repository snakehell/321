package com.icicall.lukoil.superproject.web.components.planbatches;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.time.YearMonth;

@FacesComponent(PlanBatchChooser.COMPONENT_TYPE)
public class PlanBatchChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.planbatches.PlanBatchChooser";

    public PlanBatchSearchCriteria getSearchCriteria() {
        return PlanBatchSearchCriteria.builder()
                .number(getNumber())
                .cargoType(getCargoType())
                .shippingPeriod(getShippingPeriod())
                .build();
    }

    public String getNumber() {
        return (String) getStateHelper().get(PropertyKeys.number);
    }

    public void setNumber(String number) {
        getStateHelper().put(PropertyKeys.number, number);
    }

    public CargoType getCargoType() {
        CargoType cargoType = getConfiguredCargoType();
        if (cargoType != null) {
            return cargoType;
        }
        return (CargoType) getStateHelper().get(PropertyKeys.chosenCargoType);
    }

    private CargoType getConfiguredCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    public void setCargoType(CargoType cargoType) {
        getStateHelper().put(PropertyKeys.chosenCargoType, cargoType);
    }

    public YearMonth getShippingPeriod() {
        return (YearMonth) getStateHelper().get(PropertyKeys.shippingPeriod);
    }

    public void setShippingPeriod(YearMonth shippingPeriod) {
        getStateHelper().put(PropertyKeys.shippingPeriod, shippingPeriod);
    }

    private enum PropertyKeys {
        number,
        cargoType,
        chosenCargoType,
        shippingPeriod
    }
}
