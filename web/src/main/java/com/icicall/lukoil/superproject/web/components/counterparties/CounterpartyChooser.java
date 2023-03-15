package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(CounterpartyChooser.COMPONENT_TYPE)
public class CounterpartyChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.CounterpartyChooser";

    public CounterpartySearchCriteria getSearchCriteria() {
        return CounterpartySearchCriteria.builder()
                .nameTemplate(getNameTemplate())
                .code(getCode())
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameOrKsssCodeTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameOrKsssCodeTemplate);
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    private enum PropertyKeys {
        nameTemplate,
        code
    }
}
