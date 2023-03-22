package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(ContractChooser.COMPONENT_TYPE)
public class ContractChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.contracts.ContractChooser";

    public ContractSearchCriteria getSearchCriteria() {
        return ContractSearchCriteria.builder()
                .template(getTemplate())
                .build();
    }

    public String getTemplate() {
        return (String) getStateHelper().get(PropertyKeys.template);
    }

    public void setTemplate(String template) {
        getStateHelper().put(PropertyKeys.template, template);
    }

    private enum PropertyKeys {
        template
    }
}
