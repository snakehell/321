package com.icicall.lukoil.superproject.web.components.buyerrequirements;

import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(BuyerRequirementChooser.COMPONENT_TYPE)
public class BuyerRequirementChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.buyerrequirements.BuyerRequirementChooser";

    public BuyerRequirementSearchCriteria getSearchCriteria() {
        return BuyerRequirementSearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .onlyActive(true)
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
