package com.icicall.lukoil.superproject.web.components.unloadpoints;

import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(UnloadPointChooser.COMPONENT_TYPE)
public class UnloadPointChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.unloadpoints.UnloadPointChooser";

    public UnloadPointSearchCriteria getSearchCriteria() {
        return UnloadPointSearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameTemplate);
    }

    private enum PropertyKeys {
        nameTemplate
    }
}
