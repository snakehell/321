package com.icicall.lukoil.superproject.web.components.supplyconditions;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(SupplyConditionChooser.COMPONENT_TYPE)
public class SupplyConditionChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.supplyconditions.SupplyConditionChooser";

    public SupplyConditionSearchCriteria getSearchCriteria() {
        return SupplyConditionSearchCriteria.builder()
                .nameTemplate(strip(getNameTemplate()))
                .code(strip(getCode()))
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameTemplate);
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
