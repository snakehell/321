package com.icicall.lukoil.superproject.web.components.cargoflows;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.validation.constraints.NotBlank;
import java.util.Locale;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(CargoFlowChooser.COMPONENT_TYPE)
public class CargoFlowChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.cargoflows.CargoFlowChooser";

    public CargoFlowSearchCriteria getSearchCriteria(@NotBlank String username) {
        CounterpartyDto producer = getProducer();
        SalesPlaceDto salesPlace = getSalesPlace();

        return CargoFlowSearchCriteria.builder()
                .cargoType(getCargoType())
                .market(getMarket())
                .producerId(producer == null
                        ? null
                        : producer.getId())
                .producerNameTemplate(producer == null
                        ? strip(getProducerNameTemplate())
                        : null)
                .departurePointNameTemplate(strip(getDeparturePointNameTemplate()))
                .destinationPointNameTemplate(strip(getDestinationPointNameTemplate()))
                .salesPlaceId(salesPlace == null
                        ? null
                        : salesPlace.getId())
                .salesPlaceNameTemplate(salesPlace == null
                        ? strip(getSalesPlaceNameTemplate())
                        : null)
                .businessOperation(getBusinessOperation())
                .active(true)
                .username(username)
                .restricted(isRestricted())
                .build();
    }

    public String getProducerNameTemplate() {
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return getProducer() != null
                ? getProducer().getLocalizedName(locale)
                : (String) getStateHelper().get(PropertyKeys.producerNameTemplate);
    }

    public void setProducerNameTemplate(String producerNameTemplate) {
        getStateHelper().put(PropertyKeys.producerNameTemplate, producerNameTemplate);
    }

    private CounterpartyDto getProducer() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.producer);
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
        Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return getSalesPlace() != null
                ? getSalesPlace().getLocalizedName(locale)
                : (String) getStateHelper().get(PropertyKeys.salesPlaceNameTemplate);
    }

    public void setSalesPlaceNameTemplate(String salesPlaceNameTemplate) {
        getStateHelper().put(PropertyKeys.salesPlaceNameTemplate, salesPlaceNameTemplate);
    }

    private SalesPlaceDto getSalesPlace() {
        return (SalesPlaceDto) getStateHelper().eval(PropertyKeys.salesPlace);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(PropertyKeys.cargoType);
    }

    private Market getMarket() {
        return (Market) getStateHelper().eval(PropertyKeys.market);
    }

    private BusinessOperationDto getBusinessOperation() {
        return (BusinessOperationDto) getStateHelper().eval(PropertyKeys.businessOperation);
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        cargoType,
        market,
        producerNameTemplate,
        producer,
        departurePointNameTemplate,
        destinationPointNameTemplate,
        salesPlaceNameTemplate,
        salesPlace,
        businessOperation
    }
}
