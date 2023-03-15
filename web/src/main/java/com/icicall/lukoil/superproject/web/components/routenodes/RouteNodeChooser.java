package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;

@FacesComponent(RouteNodeChooser.COMPONENT_TYPE)
public class RouteNodeChooser extends UINamingContainer {
    static final String COMPONENT_TYPE = "com.icicall.lukoil.superproject.web.components.routenodes.RouteNodeChooser";

    public RouteNodeSearchCriteria getSearchCriteria() {
        return RouteNodeSearchCriteria.builder()
                .nameOrKnoteTemplate(getNameOrKnoteTemplate())
                .code(getCode())
                .build();
    }

    public String getNameOrKnoteTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameOrKnoteTemplate);
    }

    public void setNameOrKnoteTemplate(String nameOrKnoteTemplate) {
        getStateHelper().put(PropertyKeys.nameOrKnoteTemplate, nameOrKnoteTemplate);
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    private enum PropertyKeys {
        nameOrKnoteTemplate,
        code
    }
}
