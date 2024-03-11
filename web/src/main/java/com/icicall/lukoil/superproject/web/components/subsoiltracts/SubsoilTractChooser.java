package com.icicall.lukoil.superproject.web.components.subsoiltracts;

import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(SubsoilTractChooser.COMPONENT_TYPE)
public class SubsoilTractChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.subsoiltracts.SubsoilTractChooser";

    public SubsoilTractSearchCriteria getSearchCriteria() {
        return SubsoilTractSearchCriteria.builder()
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
