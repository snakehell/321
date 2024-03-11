package com.icicall.lukoil.superproject.web.components.tariffsections;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(TariffSectionChooser.COMPONENT_TYPE)
public class TariffSectionChooser extends UINamingContainer {

    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tariffSections.TariffSectionChooser";

    public TariffSectionSearchCriteria getSearchCriteria() {
        return TariffSectionSearchCriteria.builder()
                .tariffSectionName(strip(getTariffSectionNameTemplate()))
                .code(strip(getCodeTemplate()))
                .serviceProviderName(strip(getServiceProviderNameTemplate()))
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
        return (boolean) getStateHelper().eval(TariffSectionChooser.PropertyKeys.active, true);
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
