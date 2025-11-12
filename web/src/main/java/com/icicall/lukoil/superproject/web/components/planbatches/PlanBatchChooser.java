package com.icicall.lukoil.superproject.web.components.planbatches;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.val;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import java.time.YearMonth;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus.COMPLETE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(PlanBatchChooser.COMPONENT_TYPE)
public class PlanBatchChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.planbatches.PlanBatchChooser";

    public PlanBatchSearchCriteria getSearchCriteria(String userName) {
        CounterpartyDto producer = getProducer();
        SalesPlaceDto salesPlace = getSalesPlace();
        String cargoNameTemplate = strip(getCargoNameTemplate());

        return PlanBatchSearchCriteria.builder()
                .username(userName)
                .template(strip(getTemplate()))
                .cargoType(getCargoType())
                .cargoNameTemplate(cargoNameTemplate)
                .mtrNode(cargoNameTemplate == null
                        ? getMaterialTechnicalResource()
                        : null)
                .oilType(cargoNameTemplate == null
                        ? getOilType()
                        : null)
                .shippingPeriod(getShippingPeriod())
                .producerIds(producer == null
                        ? null
                        : List.of(producer.getId()))
                .producerNameTemplate(producer == null
                        ? strip(getProducerNameTemplateValue())
                        : null)
                .salesPlacesId(extractField(salesPlace, SalesPlaceDto::getId))
                .salesPlaceNameTemplate(salesPlace == null
                        ? strip(getSalesPlaceNameTemplateValue())
                        : null)
                .planBatchTypes(getPlanBatchTypes())
                .showDeleted(showDeleted())
                .parentless(isParentless())
                .emptyTransportationOrder(isEmptyTransportationOrder())
                .readinessStatus(COMPLETE)
                .restricted(isRestricted())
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
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return producer.getLocalizedName(locale);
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

    public String getSalesPlaceNameTemplate() {
        SalesPlaceDto salesPlace = getSalesPlace();
        if (salesPlace != null) {
            val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return salesPlace.getLocalizedName(locale);
        }

        return getSalesPlaceNameTemplateValue();
    }

    public void setSalesPlaceNameTemplate(String salesPlaceNameTemplate) {
        getStateHelper().put(PropertyKeys.salesPlaceNameTemplate, salesPlaceNameTemplate);
    }

    private SalesPlaceDto getSalesPlace() {
        return (SalesPlaceDto) getStateHelper().eval(PropertyKeys.salesPlace);
    }

    private String getSalesPlaceNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.salesPlaceNameTemplate);
    }

    public String getCargoNameTemplate() {
        OilTypeDto oilType = getOilType();
        MaterialTechnicalResourceNodeDto material = getMaterialTechnicalResource();
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        if (oilType != null && material != null) {
            CargoType cargoType = getCargoType();

            if (cargoType == null) {
                return null;
            }

            return cargoType == CargoType.OIL
                    ? oilType.getLocalizedName(locale)
                    : material.getLocalizedName(locale);
        }

        if (oilType != null) {
            return oilType.getLocalizedName(locale);
        }

        if (material != null) {
            return material.getLocalizedName(locale);
        }

        return getCargoNameTemplateValue();
    }

    private MaterialTechnicalResourceNodeDto getMaterialTechnicalResource() {
        return (MaterialTechnicalResourceNodeDto) getStateHelper().eval(PropertyKeys.materialTechnicalResource);
    }

    private OilTypeDto getOilType() {
        return (OilTypeDto) getStateHelper().eval(PropertyKeys.oilType);
    }

    public void setCargoNameTemplate(String cargoNameTemplate) {
        getStateHelper().put(PropertyKeys.cargoNameTemplate, cargoNameTemplate);
    }

    private String getCargoNameTemplateValue() {
        return (String) getStateHelper().get(PropertyKeys.cargoNameTemplate);
    }

    private List<PlanBatchType> getPlanBatchTypes() {
        return (List<PlanBatchType>) getStateHelper().eval(PropertyKeys.planBatchTypes);
    }

    private boolean showDeleted() {
        return (boolean) getAttributes().get("showDeleted");
    }

    private boolean isEmptyTransportationOrder() {
        return (boolean) getAttributes().get("emptyTransportationOrder");
    }

    private boolean isParentless() {
        return (boolean) getAttributes().get("parentless");
    }

    private boolean isRestricted() {
        return (boolean) getAttributes().get("restricted");
    }

    private enum PropertyKeys {
        template,
        cargoType,
        materialTechnicalResource,
        oilType,
        cargoNameTemplate,
        chosenCargoType,
        shippingPeriod,
        producer,
        producerNameTemplate,
        salesPlace,
        salesPlaceNameTemplate,
        planBatchTypes
    }
}
