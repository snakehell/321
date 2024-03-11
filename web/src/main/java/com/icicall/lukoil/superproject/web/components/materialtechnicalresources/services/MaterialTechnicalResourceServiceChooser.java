package com.icicall.lukoil.superproject.web.components.materialtechnicalresources.services;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(MaterialTechnicalResourceServiceChooser.COMPONENT_TYPE)
public class MaterialTechnicalResourceServiceChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.materialtechnicalresources"
                    + ".services.MaterialTechnicalResourceServiceChooser";

    public String getNameSearchTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameSearchTemplate);
    }

    public void setNameSearchTemplate(String nameSearchTemplate) {
        getStateHelper().put(PropertyKeys.nameSearchTemplate, nameSearchTemplate);
    }

    public MaterialTechnicalResourceSearchCriteria getSearchCriteria() {
        return new MaterialTechnicalResourceSearchCriteria(strip(getNameSearchTemplate()));
    }

    private enum PropertyKeys {
        nameSearchTemplate
    }
}
