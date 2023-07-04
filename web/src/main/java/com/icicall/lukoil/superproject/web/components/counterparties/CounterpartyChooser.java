package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;

import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import java.util.List;

@FacesComponent(CounterpartyChooser.COMPONENT_TYPE)
public class CounterpartyChooser extends UINamingContainer {
    static final String COMPONENT_TYPE =
            "com.icicall.lukoil.superproject.web.components.counterparties.CounterpartyChooser";

    public CounterpartySearchCriteria getSearchCriteria() {
        return CounterpartySearchCriteria.builder()
                .nameTemplate(getNameTemplate())
                .code(getCode())
                .roles(getRoles())
                .build();
    }

    public String getNameTemplate() {
        return (String) getStateHelper().get(PropertyKeys.nameTemplate);
    }

    public void setNameTemplate(String nameOrKsssCodeTemplate) {
        getStateHelper().put(PropertyKeys.nameTemplate, nameOrKsssCodeTemplate);
    }

    public String getCode() {
        return (String) getStateHelper().get(PropertyKeys.code);
    }

    public void setCode(String code) {
        getStateHelper().put(PropertyKeys.code, code);
    }

    public void setRoles(List<Role> roles) {
        getStateHelper().put(PropertyKeys.roles, roles);
    }

    @SuppressWarnings("unchecked")
    public List<Role> getRoles() {
        return getStateHelper().eval(PropertyKeys.roles) != null
                ? (List<Role>) getStateHelper().eval(PropertyKeys.roles)
                : null;
    }

    private enum PropertyKeys {
        nameTemplate,
        code,
        roles
    }
}
