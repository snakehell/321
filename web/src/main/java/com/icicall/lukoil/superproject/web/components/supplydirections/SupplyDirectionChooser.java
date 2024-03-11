package com.icicall.lukoil.superproject.web.components.supplydirections;

import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(SupplyDirectionChooser.COMPONENT_TYPE)
public class SupplyDirectionChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.supplydirections.SupplyDirectionChooser";

    public SupplyDirectionSearchCriteria getSearchCriteria() {
        return SupplyDirectionSearchCriteria.builder()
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
