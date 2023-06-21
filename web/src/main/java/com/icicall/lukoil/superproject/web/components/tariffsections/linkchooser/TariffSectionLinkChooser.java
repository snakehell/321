package com.icicall.lukoil.superproject.web.components.tariffsections.linkchooser;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(TariffSectionLinkChooser.COMPONENT_TYPE)
public class TariffSectionLinkChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.tariffSections.linkchooser.TariffSectionLinkChooser";

    public TariffSectionSearchCriteria getSearchCriteria() {
        return TariffSectionSearchCriteria.builder()
                .tariffSectionName(getTariffSectionNameTemplate())
                .code(getCodeTemplate())
                .serviceProviderName(getServiceProviderNameTemplate())
                .active(getActive())
                .cargoType(getCargoType())
                .build();
    }

    public String getTariffSectionNameTemplate() {
        return (String) getStateHelper().get(TariffSectionLinkChooser.PropertyKeys.tariffSectionNameTemplate);
    }

    public void setTariffSectionNameTemplate(String tariffSectionNameTemplate) {
        getStateHelper().put(
                TariffSectionLinkChooser.PropertyKeys.tariffSectionNameTemplate, tariffSectionNameTemplate);
    }

    public String getCodeTemplate() {
        return (String) getStateHelper().get(TariffSectionLinkChooser.PropertyKeys.codeTemplate);
    }

    public void setCodeTemplate(String codeTemplate) {
        getStateHelper().put(TariffSectionLinkChooser.PropertyKeys.codeTemplate, codeTemplate);
    }

    public String getServiceProviderNameTemplate() {
        return (String) getStateHelper().get(TariffSectionLinkChooser.PropertyKeys.serviceProviderNameTemplate);
    }

    public void setServiceProviderNameTemplate(String serviceProviderNameTemplate) {
        getStateHelper().put(TariffSectionLinkChooser.PropertyKeys.serviceProviderNameTemplate,
                serviceProviderNameTemplate);
    }

    public boolean getActive() {
        return (boolean) getStateHelper().eval(TariffSectionLinkChooser.PropertyKeys.active, true);
    }

    public void setActive(boolean active) {
        getStateHelper().put(TariffSectionLinkChooser.PropertyKeys.active, active);
    }

    private CargoType getCargoType() {
        return (CargoType) getStateHelper().eval(TariffSectionLinkChooser.PropertyKeys.cargoType);
    }

    private enum PropertyKeys {
        tariffSectionNameTemplate,
        codeTemplate,
        serviceProviderNameTemplate,
        active,
        cargoType
    }
}
