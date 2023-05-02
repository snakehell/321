package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionChooserSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(TariffSectionChooser.COMPONENT_TYPE)
public class TariffSectionChooser extends UINamingContainer {

    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tariffSections.TariffSectionChooser";

    public TariffSectionChooser() {
        setActive(true);
    }

    public TariffSectionChooserSearchCriteria getSearchCriteria() {
        return TariffSectionChooserSearchCriteria.builder()
                .tariffSectionName(getTariffSectionNameTemplate())
                .code(getCodeTemplate())
                .serviceProviderName(getServiceProviderNameTemplate())
                .active(getActive())
                .cargoType(getCargoType())
                .build();
    }

    public String getTariffSectionNameTemplate() {
        return (String) getStateHelper().get(TariffSectionChooser.PropertyKeys.tariffSectionNameTemplate);
    }

    public void setTariffSectionNameTemplate(String tariffSectionNameTemplate) {
        getStateHelper().put(TariffSectionChooser.PropertyKeys.tariffSectionNameTemplate, tariffSectionNameTemplate);
    }

    public String getCodeTemplate() {
        return (String) getStateHelper().get(TariffSectionChooser.PropertyKeys.codeTemplate);
    }

    public void setCodeTemplate(String codeTemplate) {
        getStateHelper().put(TariffSectionChooser.PropertyKeys.codeTemplate, codeTemplate);
    }

    public String getServiceProviderNameTemplate() {
        return (String) getStateHelper().get(TariffSectionChooser.PropertyKeys.serviceProviderNameTemplate);
    }

    public void setServiceProviderNameTemplate(String serviceProviderNameTemplate) {
        getStateHelper().put(TariffSectionChooser.PropertyKeys.serviceProviderNameTemplate,
                serviceProviderNameTemplate);
    }

    public boolean getActive() {
        return (boolean) getStateHelper().get(TariffSectionChooser.PropertyKeys.active);
    }

    public void setActive(boolean active) {
        getStateHelper().put(TariffSectionChooser.PropertyKeys.active, active);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(TariffSectionChooser.PropertyKeys.cargoType);
    }

    private enum PropertyKeys {
        tariffSectionNameTemplate,
        codeTemplate,
        serviceProviderNameTemplate,
        active,
        cargoType
    }
}
