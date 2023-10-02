package com.icicall.lukoil.superproject.web.components.cargoflows;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.Market;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(CargoFlowChooser.COMPONENT_TYPE)
public class CargoFlowChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.cargoflows.CargoFlowChooser";

    public CargoFlowSearchCriteria getSearchCriteria() {
        return CargoFlowSearchCriteria.builder()
                .cargoType(getCargoType())
                .market(getMarket())
                .producerNameTemplate(getProducerNameTemplate())
                .departurePointNameTemplate(getDeparturePointNameTemplate())
                .destinationPointNameTemplate(getDestinationPointNameTemplate())
                .salesPlaceNameTemplate(getSalesPlaceNameTemplate())
                .build();
    }

    public String getProducerNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.producerNameTemplate);
    }

    public void setProducerNameTemplate(String producerNameTemplate) {
        getStateHelper().put(PropertyKeys.producerNameTemplate, producerNameTemplate);
    }

    public String getDeparturePointNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.departurePointNameTemplate);
    }

    public void setDeparturePointNameTemplate(String departurePointNameTemplate) {
        getStateHelper().put(PropertyKeys.departurePointNameTemplate, departurePointNameTemplate);
    }

    public String getDestinationPointNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.destinationPointNameTemplate);
    }

    public void setDestinationPointNameTemplate(String destinationPointNameTemplate) {
        getStateHelper().put(PropertyKeys.destinationPointNameTemplate, destinationPointNameTemplate);
    }

    public String getSalesPlaceNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.salesPlaceNameTemplate);
    }

    public void setSalesPlaceNameTemplate(String salesPlaceNameTemplate) {
        getStateHelper().put(PropertyKeys.salesPlaceNameTemplate, salesPlaceNameTemplate);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    private Market getMarket() {
        return (Market) getStateHelper().eval(PropertyKeys.market);
    }

    private enum PropertyKeys {
        cargoType,
        market,
        producerNameTemplate,
        departurePointNameTemplate,
        destinationPointNameTemplate,
        salesPlaceNameTemplate
    }
}
