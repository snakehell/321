package com.icicall.lukoil.superproject.web.components.counterparties.routenodes;

import com.icicall.lukoil.superproject.common.web.routenodes.CounterpartyLinkSearchCondition;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@FacesComponent(RouteNodeLinkerInlineChooser.COMPONENT_TYPE)
public class RouteNodeLinkerInlineChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.routenodes.RouteNodeLinkerInlineChooser";

    public RouteNodeSearchCriteria getSearchCriteria() {
        return RouteNodeSearchCriteria.builder()
                .counterpartyLinkSearchCondition(getCounterpartyLinkCondition())
                .nameOrKnoteTemplate(strip(getNameOrKnoteTemplate()))
                .code(strip(getCode()))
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

    private CounterpartyLinkSearchCondition getCounterpartyLinkCondition() {
        UUID excludableCounterpartyFilter = (UUID) getAttributes().get("excludableCounterpartyFilter");

        if (excludableCounterpartyFilter == null) {
            return null;
        }

        return CounterpartyLinkSearchCondition.buildExcludableCondition(excludableCounterpartyFilter);
    }

    private enum PropertyKeys {
        nameOrKnoteTemplate,
        code
    }
}
