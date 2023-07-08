package com.icicall.lukoil.superproject.web.components.counterparties.routenodes;

import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.util.UUID;

@FacesComponent(RouteNodeLinkerLinkChooser.COMPONENT_TYPE)
public class RouteNodeLinkerLinkChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.routenodes.RouteNodeLinkerLinkChooser";

    public RouteNodeSearchCriteria getSearchCriteria(UUID excludableCounterpartyRouteNodes) {
        return RouteNodeSearchCriteria.builder()
                .excludableCounterpartyRouteNodes(excludableCounterpartyRouteNodes)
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
