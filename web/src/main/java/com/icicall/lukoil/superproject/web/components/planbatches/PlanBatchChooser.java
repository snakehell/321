package com.icicall.lukoil.superproject.web.components.planbatches;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.time.YearMonth;

@FacesComponent(PlanBatchChooser.COMPONENT_TYPE)
public class PlanBatchChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.planbatches.PlanBatchChooser";

    public PlanBatchSearchCriteria getSearchCriteria() {
        CounterpartyDto producer = getProducer();
        SupplyDirectionDto supplyDirection = getSupplyDirection();

        return PlanBatchSearchCriteria.builder()
                .template(getTemplate())
                .cargoType(getCargoType())
                .shippingPeriod(getShippingPeriod())
                .producer(producer)
                .producerNameTemplate(producer == null
                        ? getProducerNameTemplateValue()
                        : null)
                .supplyDirection(supplyDirection)
                .supplyDirectionNameTemplate(supplyDirection == null
                        ? getSupplyDirectionNameTemplateValue()
                        : null)
                .build();
    }

    public String getTemplate() {
        return (String) getStateHelper().get(PropertyKeys.template);
    }

    public void setTemplate(String template) {
        getStateHelper().put(PropertyKeys.template, template);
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

    public String getProducerNameTemplate() {
        CounterpartyDto producer = getProducer();
        if (producer != null) {
            return producer.getName();
        }

        return getProducerNameTemplateValue();
    }

    public void setProducerNameTemplate(String producerNameTemplate) {
        getStateHelper().put(PropertyKeys.producerNameTemplate, producerNameTemplate);
    }

    private CounterpartyDto getProducer() {
        return (CounterpartyDto) getStateHelper().eval(PropertyKeys.producer);
    }

    private String getProducerNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.producerNameTemplate);
    }

    public String getSupplyDirectionNameTemplate() {
        SupplyDirectionDto supplyDirection = getSupplyDirection();
        if (supplyDirection != null) {
            return supplyDirection.getName();
        }

        return getSupplyDirectionNameTemplateValue();
    }

    public void setSupplyDirectionNameTemplate(String supplyDirectionNameTemplate) {
        getStateHelper().put(PropertyKeys.supplyDirectionNameTemplate, supplyDirectionNameTemplate);
    }

    private SupplyDirectionDto getSupplyDirection() {
        return (SupplyDirectionDto) getStateHelper().eval(PropertyKeys.supplyDirection);
    }

    private String getSupplyDirectionNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.supplyDirectionNameTemplate);
    }

    private enum PropertyKeys {
        template,
        cargoType,
        chosenCargoType,
        shippingPeriod,
        producer,
        producerNameTemplate,
        supplyDirection,
        supplyDirectionNameTemplate
    }
}
