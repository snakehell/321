package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(TankerChooser.COMPONENT_TYPE)
public class TankerChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.tankers.TankerChooser";

    public String getTemplate() {
        return (String) getStateHelper().get(PropertyKeys.TEMPLATE);
    }

    public void setTemplate(String nameTemplate) {
        getStateHelper().put(PropertyKeys.TEMPLATE, nameTemplate);
    }

    public SearchCriteria getSearchCriteria() {
        return SearchCriteria.builder()
                .template(getTemplate())
                .build();
    }

    private enum PropertyKeys {
        TEMPLATE
    }
}
